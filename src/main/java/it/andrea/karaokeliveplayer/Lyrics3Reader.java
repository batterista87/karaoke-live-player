package it.andrea.karaokeliveplayer;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class Lyrics3Reader {

	public static boolean hasLyrics(Path path) throws IOException {
		try (PushbackInputStream input = new PushbackInputStream(
				new BufferedInputStream(Files.newInputStream(path)), 8192)) {
			byte[] beginPattern = "LYRICSBEGIN".getBytes(StandardCharsets.ISO_8859_1);
			return findSequence(input, beginPattern) && hasLyricsField(input);
		}
	}

	private static boolean hasLyricsField(InputStream input) throws IOException {
		while (true) {
			byte[] tagBytes = input.readNBytes(3);
			byte[] lengthBytes = input.readNBytes(5);
			if (tagBytes.length != 3 || lengthBytes.length != 5)
				return false;

			String tag = new String(tagBytes, StandardCharsets.ISO_8859_1);
			String lengthText = new String(lengthBytes, StandardCharsets.ISO_8859_1);
			if (!lengthText.matches("\\d{5}"))
				return false;

			int length = Integer.parseInt(lengthText);
			if (tag.equals("LYR")) {
				byte[] lyrics = input.readNBytes(length);
				return lyrics.length == length
						&& !new String(lyrics, StandardCharsets.ISO_8859_1).isBlank();
			}
			input.skipNBytes(length);
		}
	}

	private static boolean findSequence(PushbackInputStream input, byte[] pattern) throws IOException {
		int[] fallback = new int[pattern.length];
		for (int i = 1, matched = 0; i < pattern.length; i++) {
			while (matched > 0 && pattern[i] != pattern[matched])
				matched = fallback[matched - 1];
			if (pattern[i] == pattern[matched])
				matched++;
			fallback[i] = matched;
		}

		byte[] buffer = new byte[8192];
		int matched = 0;
		int count;
		while ((count = input.read(buffer)) != -1) {
			for (int i = 0; i < count; i++) {
				byte next = buffer[i];
				while (matched > 0 && next != pattern[matched])
					matched = fallback[matched - 1];
				if (next == pattern[matched])
					matched++;
				if (matched == pattern.length) {
					input.unread(buffer, i + 1, count - i - 1);
					return true;
				}
			}
		}
		return false;
	}

	public static String readLyrics(Path path) throws IOException {

	    byte[] data = Files.readAllBytes(path);

	    // Cerca LYRICSBEGIN
	    byte[] beginPattern = "LYRICSBEGIN".getBytes(StandardCharsets.ISO_8859_1);
	    int begin = indexOf(data, beginPattern);
	    if (begin < 0) return "";

	    // Cerca LYRICS200
	    byte[] endPattern = "LYRICS200".getBytes(StandardCharsets.ISO_8859_1);
	    int end = indexOf(data, endPattern, begin);
	    if (end < 0) return "";

	    // Estraggo il blocco tra BEGIN e 200
	    int blockStart = begin + beginPattern.length;
	    int blockEnd = end;
	    byte[] block = Arrays.copyOfRange(data, blockStart, blockEnd);

	    int pos = 0;

	    while (pos + 3 + 5 <= block.length) {

	        // TAG (3 byte)
	        String tag = new String(block, pos, 3, StandardCharsets.ISO_8859_1);
	        pos += 3;

	        // LENGTH (5 byte numerici)
	        String lenStr = new String(block, pos, 5, StandardCharsets.ISO_8859_1);
	        pos += 5;

	        if (!lenStr.matches("\\d{5}"))
	            return "";  // fallback

	        int len = Integer.parseInt(lenStr);

	        // Se il campo eccede il blocco → file malformato
	        if (pos + len > block.length)
	            return "";  // fallback

	        // Se è il campo LYR → estrai lyrics
	        if (tag.equals("LYR")) {
	            return new String(block, pos, len, StandardCharsets.ISO_8859_1).trim();
	        }

	        // Salta il contenuto del campo
	        pos += len;
	    }

	    // Nessun LYR trovato → stringa vuota
	    return "";
	}

    private static int indexOf(byte[] data, byte[] pat) {
        return indexOf(data, pat, 0);
    }

    private static int indexOf(byte[] data, byte[] pat, int offset) {
        outer:
        for (int i = offset; i <= data.length - pat.length; i++) {
            for (int j = 0; j < pat.length; j++)
                if (data[i + j] != pat[j]) continue outer;
            return i;
        }
        return -1;
    }
}