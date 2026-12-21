package it.andrea.karaokeliveplayer;

import java.util.function.IntSupplier;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

final class SongListCell extends ListCell<SongListEntry> {

	private final IntSupplier songFontSize;
	private final IntSupplier headerFontSize;
	private final Label songTitle = new Label();
	private final Label lyricsMarker = new Label();
	private final Label folderIcon = new Label("📁");
	private final Label headerTitle = new Label();
	private final HBox songRow = new HBox(8, songTitle, lyricsMarker);
	private final HBox subfolderRow = new HBox(6, folderIcon, headerTitle);

	SongListCell(IntSupplier songFontSize, IntSupplier headerFontSize) {
		this.songFontSize = songFontSize;
		this.headerFontSize = headerFontSize;
		songTitle.setTextFill(Color.WHITE);
		songTitle.setMaxWidth(Double.MAX_VALUE);
		songRow.setAlignment(Pos.CENTER_LEFT);
		songRow.prefWidthProperty().bind(widthProperty().subtract(16));
		songRow.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(songTitle, Priority.ALWAYS);
		lyricsMarker.setAlignment(Pos.CENTER);
		lyricsMarker.setMinWidth(28);
		lyricsMarker.setPrefWidth(28);
		lyricsMarker.setMaxWidth(28);
		lyricsMarker.setStyle(
				"-fx-background-color: #555; -fx-text-fill: white; -fx-background-radius: 4; "
						+ "-fx-padding: 2 6; -fx-font-family: Arial; -fx-font-size: 12px; -fx-font-weight: bold;");
		lyricsMarker.setTooltip(new Tooltip("Contiene lyrics"));
		subfolderRow.setAlignment(Pos.CENTER_LEFT);
		subfolderRow.setMaxWidth(Double.MAX_VALUE);
		headerTitle.setTextFill(Color.LIGHTGRAY);
		HBox.setHgrow(headerTitle, Priority.ALWAYS);
		folderIcon.setTextFill(Color.LIGHTGRAY);
		folderIcon.setManaged(false);
		folderIcon.setVisible(false);
	}

	@Override
	protected void updateItem(SongListEntry item, boolean empty) {
		super.updateItem(item, empty);
		setDisable(false);
		setStyle("");
		setOpacity(1);
		setText(null);
		setGraphic(null);
		setTooltip(null);
		setAccessibleText(null);
		if (empty || item == null)
			return;

		if (item instanceof SongEntry songEntry) {
			String title = songEntry.file().getName().replaceAll("\\.mp3$", "").replaceAll("\\.MP3$", "");
			songTitle.setText(title);
			songTitle.setFont(Font.font("Arial", FontWeight.BOLD, songFontSize.getAsInt()));
			lyricsMarker.setText(songEntry.hasLyrics() ? "T" : "");
			lyricsMarker.setVisible(songEntry.hasLyrics());
			lyricsMarker.setManaged(songEntry.hasLyrics());
			setGraphic(songRow);
			setAccessibleText(songEntry.hasLyrics() ? title + ", contiene lyrics" : title);
		} else if (item instanceof SectionHeader header) {
			setText(null);
			setStyle("-fx-opacity: 1;");
			setDisable(true);
			folderIcon.setFont(Font.font("Arial", FontWeight.NORMAL, headerFontSize.getAsInt()));
			headerTitle.setText(header.title());
			headerTitle.setFont(Font.font("Arial", FontWeight.BOLD, headerFontSize.getAsInt()));
			if (header.subfolder()) {
				folderIcon.setManaged(true);
				folderIcon.setVisible(true);
			} else {
				folderIcon.setManaged(false);
				folderIcon.setVisible(false);
			}
			setGraphic(subfolderRow);
			setAccessibleText(header.title());
		} else if (item instanceof SongListSpacer) {
			setText(" ");
			setDisable(true);
			setOpacity(0);
		}
	}
}
