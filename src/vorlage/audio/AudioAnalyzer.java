package vorlage.audio;

import java.io.IOException;

/*
  Hauptklasse, gibt infos aus.
 */

public class AudioAnalyzer {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Bitte geben sie eine Wav-Datei, damit das Programm laufen kann.");
            System.out.println("Bitte im Terminal angeben für manuelle testung:");
            System.out.println("java vorlage.audio.AudioAnalyzer <Datei1.wav>");
            System.out.println("Beispiel:");
            System.out.println("java -cp out vorlage.audio.AudioAnalyzer samples/musik_19.wav samples/sprache_19.wav");
            return;
        }

        for (String file : args) {
            System.out.println("\nAnalysierte Datei ist: " + file);
            WavFileReader reader = new WavFileReader();
            try {
                reader.readWav(file);
                System.out.println("Kanäle       : " + reader.getNumChannels());
                System.out.println("Abtastrate   : " + reader.getSampleRate() + " Hz");
                System.out.println("Bit-Tiefe    : " + reader.getValidBits() + " Bit");
                System.out.println("Frames       : " + reader.getNumFrames());
                double dauer = (double) reader.getNumFrames() / reader.getSampleRate();
                System.out.printf("Dauer        : %.3f Sekunden%n", dauer);
                System.out.println("Checks       : Stereo=" + (reader.getNumChannels() == 2)
                        + ", 16bit=" + (reader.getValidBits() == 16)
                        + ", 44.1kHz=" + (reader.getSampleRate() == 44100));
            } catch (InvalidWavFileException | IOException e) {
                System.err.println("Fehler leider beim Lesen: " + e.getMessage());
            }
        }

        System.out.println("\nFertig.");
    }
}