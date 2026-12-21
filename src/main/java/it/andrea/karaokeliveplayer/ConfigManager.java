package it.andrea.karaokeliveplayer;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private final Properties props = new Properties();
    private final Path configPath;

    public ConfigManager() {
        configPath = Paths.get(System.getProperty("user.dir")).resolve(CONFIG_FILE);
        load();
    }

    private void load() {
        if (Files.exists(configPath)) {
            try (InputStream in = Files.newInputStream(configPath)) {
                props.load(in);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void save() {
        try (OutputStream out = Files.newOutputStream(configPath)) {
            props.store(out, "Karaoke Live Player configuration");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setRootFolder(String path) {
        props.setProperty("rootFolder", path);
    }

    public String getRootFolder() {
        return props.getProperty("rootFolder", "");
    }

    public void setShowSubfolders(boolean show) {
        props.setProperty("showSubfolders", Boolean.toString(show));
    }

    public boolean getShowSubfolders() {
        return Boolean.parseBoolean(props.getProperty("showSubfolders", "true"));
    }

    public void setDetectLyrics(boolean detect) {
        props.setProperty("detectLyrics", Boolean.toString(detect));
    }

    public boolean getDetectLyrics() {
        return Boolean.parseBoolean(props.getProperty("detectLyrics", "true"));
    }

    public int getGenreFontSize() {
        return getListFontSize("genreFontSize", 20);
    }

    public void setGenreFontSize(int size) {
        props.setProperty("genreFontSize", Integer.toString(size));
    }

    public int getSongFontSize() {
        return getListFontSize("songFontSize", 20);
    }

    public void setSongFontSize(int size) {
        props.setProperty("songFontSize", Integer.toString(size));
    }

    public int getSongHeaderFontSize() {
        return getListFontSize("songHeaderFontSize", 16);
    }

    public void setSongHeaderFontSize(int size) {
        props.setProperty("songHeaderFontSize", Integer.toString(size));
    }

    private int getListFontSize(String key, int defaultSize) {
        try {
            int size = Integer.parseInt(props.getProperty(key, Integer.toString(defaultSize)));
            int normalized = (int) (Math.round(size / 2.0) * 2);
            return Math.max(12, Math.min(36, normalized));
        } catch (NumberFormatException e) {
            return defaultSize;
        }
    }
    
    public void setLyricsFontSize(double size) {
        props.setProperty("lyricsFontSize", Double.toString(size));
    }

    public double getLyricsFontSize() {
        try {
            return Double.parseDouble(props.getProperty("lyricsFontSize", "20"));
        } catch (Exception e) {
            return 20;  // valore di fallback
        }
    }

    public void setLyricsLineSpacing(double size) {
        props.setProperty("lyricsLineSpacing", Double.toString(size));
    }

    public double getLyricsLineSpacing() {
        try {
            double size = Double.parseDouble(props.getProperty("lyricsLineSpacing", "8"));
            int normalized = (int) (Math.round(size / 2.0) * 2);
            return Math.max(0, Math.min(30, normalized));
        } catch (Exception e) {
            return 8;
        }
    }
    
    public int getPopoutFontSize() {
        return Integer.parseInt(props.getProperty("popoutFontSize", "54"));
    }

    public void setPopoutFontSize(int size) {
        props.setProperty("popoutFontSize", String.valueOf(size));
    }
    
}