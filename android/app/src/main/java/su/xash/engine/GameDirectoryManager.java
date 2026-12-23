package su.xash.engine;

import android.content.Context;

import androidx.documentfile.provider.DocumentFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

final class GameDirectoryManager {
	private GameDirectoryManager() {
	}

	static String validate(DocumentFile root) {
		DocumentFile cstrike = root.findFile("cstrike");
		DocumentFile valve = root.findFile("valve");

		if (cstrike == null || !cstrike.isDirectory())
			return "Missing required folder: cstrike";
		if (valve == null || !valve.isDirectory())
			return "Missing required folder: valve";

		if (!hasFile(cstrike, "liblist.gam"))
			return "Missing cstrike/liblist.gam";
		if (!hasFile(valve, "liblist.gam"))
			return "Missing valve/liblist.gam";
		if (!containsNamedExtension(cstrike, "wad") && !containsNamedExtension(valve, "wad"))
			return "No recognizable .wad game archive was found.";

		return null;
	}

	private static boolean hasFile(DocumentFile directory, String name) {
		DocumentFile file = directory.findFile(name);
		return file != null && file.isFile();
	}

	private static boolean containsNamedExtension(DocumentFile directory, String extension) {
		for (DocumentFile file : directory.listFiles()) {
			if (file.isDirectory())
				continue;
			String name = file.getName();
			if (name != null && name.toLowerCase(java.util.Locale.ROOT).endsWith("." + extension))
				return true;
		}
		return false;
	}

	static void stage(Context context, DocumentFile root, File destination) throws Exception {
		File temporary = new File(destination.getParentFile(), destination.getName() + ".tmp");
		deleteRecursively(temporary);
		if (!temporary.mkdirs())
			throw new IllegalStateException("Could not create app-private staging storage.");

		try {
			copyDirectory(context, root.findFile("cstrike"), new File(temporary, "cstrike"));
			copyDirectory(context, root.findFile("valve"), new File(temporary, "valve"));
			deleteRecursively(destination);
			if (!temporary.renameTo(destination))
				throw new IllegalStateException("Could not finalize staged game files.");
		} catch (Exception e) {
			deleteRecursively(temporary);
			throw e;
		}
	}

	private static void copyDirectory(Context context, DocumentFile source, File target) throws Exception {
		if (source == null || !source.isDirectory())
			throw new IllegalArgumentException("The required game folder is missing.");
		if (!target.mkdirs())
			throw new IllegalStateException("Could not create staging folder: " + target.getName());

		for (DocumentFile entry : source.listFiles()) {
			String name = entry.getName();
			if (name == null)
				continue;

			File targetEntry = new File(target, name);
			if (entry.isDirectory()) {
				copyDirectory(context, entry, targetEntry);
			} else if (entry.isFile()) {
				try (InputStream input = context.getContentResolver().openInputStream(entry.getUri());
					 OutputStream output = new FileOutputStream(targetEntry)) {
					if (input == null)
						throw new IllegalStateException("Could not open: " + name);
					copyStream(input, output);
				}
			}
		}
	}

	private static void copyStream(InputStream input, OutputStream output) throws Exception {
		byte[] buffer = new byte[1024 * 256];
		int read;
		while ((read = input.read(buffer)) != -1)
			output.write(buffer, 0, read);
	}

	private static void deleteRecursively(File file) {
		if (file == null || !file.exists())
			return;
		if (file.isDirectory()) {
			File[] children = file.listFiles();
			if (children != null) {
				for (File child : children)
					deleteRecursively(child);
			}
		}
		file.delete();
	}
}
