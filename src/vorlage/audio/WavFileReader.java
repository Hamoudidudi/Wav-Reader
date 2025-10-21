package vorlage.audio;

import java.io.*;

/**
 * Diese Klasse liest die  WAV-Dateien und kann ihre Informationen ausgeben.
 * Unterstützt PCM WAV mit 16 Bit.
 */
public class WavFileReader {
    private int numChannels;
    private long numFrames;
    private int validBits;
    private long sampleRate;
    private short[] sound;


    // Liest eine WAV-Datei ein
    public void readWav(String filePath) throws IOException, InvalidWavFileException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Datei würde nicht gefunden :/ " + filePath);
        }

        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            // Header: "RIFF"
            byte[] riffHeader = new byte[4];
            in.readFully(riffHeader);
            if (!new String(riffHeader).equals("RIFF")) {
                throw new InvalidWavFileException("RIFF-Header ist nicht gültig.");
            }

            in.skipBytes(4); // Größe überspringen

            // Format "WAVE"
            byte[] waveHeader = new byte[4];
            in.readFully(waveHeader);
            if (!new String(waveHeader).equals("WAVE")) {
                throw new InvalidWavFileException("Kein gültiges WAVE-Format.");
            }

            // Fmt-Chunk
            byte[] fmtChunkID = new byte[4];
            in.readFully(fmtChunkID);
            if (!new String(fmtChunkID).equals("fmt ")) {
                throw new InvalidWavFileException("Erwarte fmt-Chunk, gefunden: " + new String(fmtChunkID));
            }

            int fmtChunkSize = Integer.reverseBytes(in.readInt());
            int audioFormat = Short.reverseBytes(in.readShort());
            numChannels = Short.reverseBytes(in.readShort());
            sampleRate = Integer.reverseBytes(in.readInt()) & 0xffffffffL;
            in.skipBytes(6); // ByteRate + BlockAlign
            validBits = Short.reverseBytes(in.readShort());

            // Nur PCM mit 16 Bit wird unterstützt
            if (audioFormat != 1 || validBits != 16) {
                throw new InvalidWavFileException("Nur PCM 16 Bit wird unterstützt.");
            }

            // Suche data-Chunk
            byte[] chunkID = new byte[4];
            in.readFully(chunkID);
            while (!new String(chunkID).equals("data")) {
                int chunkSize = Integer.reverseBytes(in.readInt());
                in.skipBytes(chunkSize);
                in.readFully(chunkID);
            }

            int dataSize = Integer.reverseBytes(in.readInt());
            numFrames = dataSize / (numChannels * 2); // 16 Bit = 2 Bytes

            // Daten einlesen
            sound = new short[(int) numFrames * numChannels];
            for (int i = 0; i < sound.length; i++) {
                sound[i] = Short.reverseBytes(in.readShort());
            }
        }
    }

    // Getter
    public int getNumChannels() { return numChannels; }
    public long getNumFrames() { return numFrames; }
    public int getValidBits() { return validBits; }
    public long getSampleRate() { return sampleRate; }
    public short[] getSoundData() { return sound; }
}