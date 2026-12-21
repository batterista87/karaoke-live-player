package it.andrea.karaokeliveplayer;

import java.io.File;

sealed interface SongListEntry permits SongEntry, SectionHeader, SongListSpacer {
}

record SongEntry(File file, boolean hasLyrics) implements SongListEntry {
}

record SectionHeader(String title, boolean subfolder) implements SongListEntry {
}

record SongListSpacer() implements SongListEntry {
}
