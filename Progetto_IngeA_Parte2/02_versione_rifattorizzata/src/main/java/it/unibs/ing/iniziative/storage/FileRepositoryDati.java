package it.unibs.ing.iniziative.storage;

import java.io.*;

/**
 * Implementazione su file binario (Java Serialization) di {@link RepositoryDati}.
 * Applica il pattern Convert Exception incapsulando {@link IOException} e {@link ClassNotFoundException}
 * in {@link PersistenzaException}. Nessun output diretto su System.out/System.err.
 */
public class FileRepositoryDati implements RepositoryDati {

    public static final String FILE_DATI_DEFAULT = "dati_sistema.dat";
    private final File fileDati;

    public FileRepositoryDati() {
        this(new File(FILE_DATI_DEFAULT));
    }

    public FileRepositoryDati(String percorsoFile) {
        this(new File(percorsoFile));
    }

    public FileRepositoryDati(File fileDati) {
        assert fileDati != null : "Precondizione violata: il file dati non può essere nullo";
        this.fileDati = fileDati;
    }

    public File getFileDati() {
        return fileDati;
    }

    @Override
    public DatiSistema carica() throws PersistenzaException {
        if (!fileDati.exists()) {
            return new DatiSistema();
        }
        try (FileInputStream fis = new FileInputStream(fileDati);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            Object obj = ois.readObject();
            if (!(obj instanceof DatiSistema)) {
                throw new PersistenzaException("Il file '" + fileDati.getPath() + "' non contiene un oggetto DatiSistema valido.");
            }
            DatiSistema dati = (DatiSistema) obj;
            assert dati.checkInvariant() : "Invariante violato sui dati caricati da file";
            return dati;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenzaException("Impossibile caricare i dati dal file '" + fileDati.getPath() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void salva(DatiSistema dati) throws PersistenzaException {
        assert dati != null && dati.checkInvariant() : "Precondizione violata: dati nulli o invariante violato";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDati))) {
            oos.writeObject(dati);
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile salvare i dati sul file '" + fileDati.getPath() + "': " + e.getMessage(), e);
        }
    }
}
