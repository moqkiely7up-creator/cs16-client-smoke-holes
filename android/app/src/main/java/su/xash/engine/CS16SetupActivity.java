package su.xash.engine;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CS16SetupActivity extends AppCompatActivity {
	private static final String PREFS = "cs16_reforged";
	private static final String SELECTED_URI = "selected_directory_uri";
	private static final String STAGED_DIRECTORY = "staged_directory";
	private static final String STAGE_DIRECTORY = "game";

	private TextView status;
	private Button chooseButton;
	private Button launchButton;
	private ProgressBar progress;
	private final ExecutorService executor = Executors.newSingleThreadExecutor();
	private ActivityResultLauncher<Intent> directoryPicker;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		LinearLayout layout = new LinearLayout(this);
		layout.setOrientation(LinearLayout.VERTICAL);
		layout.setPadding(48, 48, 48, 48);

		status = new TextView(this);
		status.setTextSize(16);
		status.setText("Choose your legally obtained Counter-Strike 1.6 directory.");

		progress = new ProgressBar(this);
		progress.setIndeterminate(true);
		progress.setVisibility(ProgressBar.GONE);

		chooseButton = new Button(this);
		chooseButton.setText("Select game directory");

		launchButton = new Button(this);
		launchButton.setText("Launch CS16 Reforged");
		launchButton.setEnabled(false);

		layout.addView(status);
		layout.addView(progress);
		layout.addView(chooseButton);
		layout.addView(launchButton);
		setContentView(layout);

		directoryPicker = registerForActivityResult(
			new ActivityResultContracts.StartActivityForResult(),
			result -> {
				if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null)
					return;

				Uri uri = result.getData().getData();
				if (uri == null)
					return;

				try {
					getContentResolver().takePersistableUriPermission(
						uri,
						Intent.FLAG_GRANT_READ_URI_PERMISSION
							| Intent.FLAG_GRANT_WRITE_URI_PERMISSION
					);
				} catch (SecurityException ignored) {
					getContentResolver().takePersistableUriPermission(
						uri,
						Intent.FLAG_GRANT_READ_URI_PERMISSION
					);
				}

				stageSelectedDirectory(uri);
			}
		);

		chooseButton.setOnClickListener(view -> openDirectoryPicker());
		launchButton.setOnClickListener(view -> launchGame());

		String stagedPath = getPrefs().getString(STAGED_DIRECTORY, null);
		if (stagedPath != null && new File(stagedPath).isDirectory()) {
			status.setText("Saved game directory is ready.");
			launchButton.setEnabled(true);
		}
	}

	private SharedPreferences getPrefs() {
		return getSharedPreferences(PREFS, MODE_PRIVATE);
	}

	private void openDirectoryPicker() {
		Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
		intent.addFlags(
			Intent.FLAG_GRANT_READ_URI_PERMISSION
				| Intent.FLAG_GRANT_WRITE_URI_PERMISSION
				| Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
		);
		directoryPicker.launch(intent);
	}

	private void stageSelectedDirectory(Uri uri) {
		progress.setVisibility(ProgressBar.VISIBLE);
		chooseButton.setEnabled(false);
		launchButton.setEnabled(false);
		status.setText("Validating and staging game files...");

		executor.execute(() -> {
			try {
				DocumentFile root = DocumentFile.fromTreeUri(this, uri);
				if (root == null)
					throw new IllegalArgumentException("The selected directory could not be opened.");

				String validationError = GameDirectoryManager.validate(root);
				if (validationError != null)
					throw new IllegalArgumentException(validationError);

				File staged = new File(getFilesDir(), STAGE_DIRECTORY);
				GameDirectoryManager.stage(this, root, staged);

				getPrefs().edit()
					.putString(SELECTED_URI, uri.toString())
					.putString(STAGED_DIRECTORY, staged.getAbsolutePath())
					.apply();

				runOnUiThread(() -> {
					progress.setVisibility(ProgressBar.GONE);
					chooseButton.setEnabled(true);
					launchButton.setEnabled(true);
					status.setText("Game files validated and ready.");
				});
			} catch (Exception e) {
				runOnUiThread(() -> {
					progress.setVisibility(ProgressBar.GONE);
					chooseButton.setEnabled(true);
					status.setText(e.getMessage() == null
						? "The selected directory could not be used."
						: e.getMessage());
				});
			}
		});
	}

	private void launchGame() {
		String stagedPath = getPrefs().getString(STAGED_DIRECTORY, null);
		if (stagedPath == null) {
			status.setText("Select a valid game directory first.");
			return;
		}

		Intent intent = new Intent(this, XashActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		intent.putExtra("gamedir", "cstrike");
		intent.putExtra("gamelibdir", getApplicationInfo().nativeLibraryDir);
		intent.putExtra("basedir", stagedPath);
		intent.putExtra("argv", "-dev 2 -log -dll @yapb");
		intent.putExtra("package", getPackageName());
		startActivity(intent);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		executor.shutdownNow();
	}
}
