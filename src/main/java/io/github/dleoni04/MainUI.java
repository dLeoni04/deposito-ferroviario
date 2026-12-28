package io.github.dleoni04;

import io.github.dleoni04.exceptions.MatricolaNonValidaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class MainUI {

    private static final Logger log = LoggerFactory.getLogger(MainUI.class);

    private Deposito deposito;
    private boolean depositoInizializzato = false;

    private JFrame frame;
    private JTextArea outputArea;

    // Campi di testo per configurazione deposito
    private JTextField nomeDepositoField;
    private JTextField indirizzoDepositoField;
    private JButton creaDepositoButton;

    // Campi di testo per operazioni sui treni
    private JTextField modelloField;
    private JTextField matricolaField;
    private JTextField annoCostruzioneField;
    private JTextField matricolaRimuoviField;

    // Pulsanti operazioni
    private JButton visualizzaButton;
    private JButton aggiungiButton;
    private JButton rimuoviButton;
    private JButton cercaButton;
    private JButton esciButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainUI().avviaInterfaccia());
    }

    private void avviaInterfaccia() {
        frame = new JFrame("Gestionale Deposito");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(820, 650);
        frame.setLocationRelativeTo(null);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(outputArea);

        // Reindirizza System.out verso la JTextArea mantenendo intatti i messaggi
        PrintStream guiOut = new PrintStream(new OutputStream() {
            private final StringBuilder buffer = new StringBuilder();

            @Override
            public void write(int b) {
                buffer.append((char) b);
                if (b == '\n') {
                    flushBuffer();
                }
            }

            @Override
            public void write(byte[] b, int off, int len) {
                String text = new String(b, off, len, StandardCharsets.UTF_8);
                buffer.append(text);
                if (text.indexOf('\n') >= 0) {
                    flushBuffer();
                }
            }

            @Override
            public void flush() {
                flushBuffer();
            }

            private void flushBuffer() {
                if (buffer.length() > 0) {
                    String chunk = buffer.toString();
                    buffer.setLength(0);
                    SwingUtilities.invokeLater(() -> {
                        outputArea.append(chunk);
                        outputArea.setCaretPosition(outputArea.getDocument().getLength());
                    });
                }
            }
        }, true, StandardCharsets.UTF_8);
        System.setOut(guiOut);

        JPanel pannelloControlli = new JPanel();
        pannelloControlli.setLayout(new BoxLayout(pannelloControlli, BoxLayout.Y_AXIS));

        pannelloControlli.add(creaPannelloConfigurazione());
        pannelloControlli.add(creaPannelloOperazioni());

        frame.setLayout(new BorderLayout(8, 8));
        frame.add(pannelloControlli, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        stampaIntestazioneConfigurazione();
        aggiornaStatoControlli(false);

        frame.setVisible(true);
    }

    private JPanel creaPannelloConfigurazione() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Configurazione Deposito"));

        nomeDepositoField = new JTextField();
        indirizzoDepositoField = new JTextField();
        creaDepositoButton = new JButton("Crea Deposito");

        panel.add(new JLabel("Nome deposito:"));
        panel.add(nomeDepositoField);
        panel.add(new JLabel("Indirizzo deposito:"));
        panel.add(indirizzoDepositoField);
        panel.add(new JLabel(""));
        panel.add(creaDepositoButton);

        creaDepositoButton.addActionListener(e -> gestisciCreazioneDeposito());

        return panel;
    }

    private JPanel creaPannelloOperazioni() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Operazioni Deposito"));

        JPanel campiPanel = new JPanel(new GridLayout(4, 2, 6, 6));
        modelloField = new JTextField();
        matricolaField = new JTextField();
        annoCostruzioneField = new JTextField();
        matricolaRimuoviField = new JTextField();

        campiPanel.add(new JLabel("Modello treno:"));
        campiPanel.add(modelloField);
        campiPanel.add(new JLabel("Matricola treno ([A-Z]{2}[0-9]{3}-[0-9]{3}):"));
        campiPanel.add(matricolaField);
        campiPanel.add(new JLabel("Anno costruzione treno:"));
        campiPanel.add(annoCostruzioneField);
        campiPanel.add(new JLabel("Matricola da rimuovere:"));
        campiPanel.add(matricolaRimuoviField);

        JPanel pulsantiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        visualizzaButton = new JButton("1. Visualizza il deposito a schermo");
        aggiungiButton = new JButton("2. Aggiungi nuovo treno");
        rimuoviButton = new JButton("3. Rimuovi treno");
        cercaButton = new JButton("4. Cerca un treno in base alla sua matricola");
        esciButton = new JButton("5. Esci");

        pulsantiPanel.add(visualizzaButton);
        pulsantiPanel.add(aggiungiButton);
        pulsantiPanel.add(rimuoviButton);
        pulsantiPanel.add(cercaButton);
        pulsantiPanel.add(esciButton);

        visualizzaButton.addActionListener(e -> gestisciVisualizzaDeposito());
        aggiungiButton.addActionListener(e -> gestisciAggiungiTreno());
        rimuoviButton.addActionListener(e -> gestisciRimuoviTreno());
        cercaButton.addActionListener(e -> gestisciCercaTreno());
        esciButton.addActionListener(e -> gestisciEsci());

        panel.add(campiPanel, BorderLayout.CENTER);
        panel.add(pulsantiPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void stampaIntestazioneConfigurazione() {
        // TODO Implementare un controllo per verificare se un file .json già esiste e chiedere all'utente se desidera caricare i dati nel json se presente
        System.out.println("==================================================");
        System.out.println("       GESTIONALE DEPOSITO - CONFIGURAZIONE       ");
        System.out.println("==================================================");
        System.out.println("Benvenuto nel tuo nuovo deposito! Iniziamo con la configurazione base:\n");
        System.out.print(" -> Inserisci il nome del deposito: ");
        System.out.print(" -> Inserisci l'indirizzo del deposito: ");
    }

    private void stampaMenu() {
        System.out.println("\n==================================================");
        System.out.println("                  MENU DEPOSITO                   ");
        System.out.println("==================================================");
        System.out.println(" 1. Visualizza il deposito a schermo");
        System.out.println(" 2. Aggiungi nuovo treno");
        System.out.println(" 3. Rimuovi treno");
        System.out.println(" 4. Cerca un treno in base alla sua matricola");
        System.out.println(" 5. Esci");
        System.out.println("--------------------------------------------------");
        System.out.print("Scegli una delle operazioni (1-7): ");
    }

    private void gestisciCreazioneDeposito() {
        String nomeDeposito = nomeDepositoField.getText();
        String indirizzoDeposito = indirizzoDepositoField.getText();

        deposito = new Deposito(nomeDeposito, indirizzoDeposito);
        try {
            GestioneDeposito.salvaSuFile(deposito);
        } catch (IOException e) {
            log.error("Errore nella creazione del deposito: ", e);
        }
        //System.out.println("\n[+] Deposito creato con successo!");
        log.info("Deposito creato con successo!");

        depositoInizializzato = true;
        aggiornaStatoControlli(true);
        stampaMenu();
    }

    private void gestisciVisualizzaDeposito() {
        if (!depositoInizializzato) {
            return;
        }
        System.out.println("1");
        try {
            GestioneDeposito.stampaDeposito(deposito);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        stampaMenu();
    }

    private void gestisciAggiungiTreno() {
        if (!depositoInizializzato) {
            return;
        }
        System.out.println("2");
        System.out.println("\n--- AGGIUNTA NUOVO TRENO ---");
        System.out.print(" -> Inserisci il modello del treno: ");
        String modello = modelloField.getText();
        System.out.println(modello);

        // TODO Scrivere un pattern più leggibile dall'utente
        System.out.print(" -> Inserisci la matricola del treno (pattern da rispettare: [A-Z]{2}[0-9]{3}-[0-9]{3}): ");
        String matricola = matricolaField.getText();
        System.out.println(matricola);

        // Controllo della matricola tramite espressione regolare
        boolean matrValida = Pattern.matches("[A-Z]{2}[0-9]{3}-[0-9]{3}", matricola);
        if (!matrValida) {
            throw new MatricolaNonValidaException("La matricola inserita non rispetta il pattern indicato");
        }

        System.out.print(" -> Inserisci l'anno di costruzione del treno: ");
        String annoTesto = annoCostruzioneField.getText();
        System.out.println(annoTesto);
        int annoCostruzione = Integer.parseInt(annoTesto);

        Treno nuovoTreno = new Treno(modello, matricola, annoCostruzione);

        try {
            GestioneDeposito.aggiungiTreno(deposito, nuovoTreno);
        } catch (IOException e) {
            log.error("Errore nell'aggiornamento del file: ", e);
        }

        modelloField.setText("");
        matricolaField.setText("");
        annoCostruzioneField.setText("");
        stampaMenu();
    }

    private void gestisciRimuoviTreno() {
        if (!depositoInizializzato) {
            return;
        }
        System.out.println("3");
        System.out.println("Inserisci la matricola del treno che vuoi rimuovere dal deposito: ");
        String matricolaDaRimuovere = matricolaRimuoviField.getText();
        System.out.println(matricolaDaRimuovere);

        try {
            GestioneDeposito.rimuoviTreno(deposito, matricolaDaRimuovere);
        } catch (IOException e) {
            log.error("Errore nell'aggiornamento del file: ", e);
        }

        matricolaRimuoviField.setText("");
        stampaMenu();
    }

    private void gestisciCercaTreno() {
        if (!depositoInizializzato) {
            return;
        }
        System.out.println("4");
        log.info("Funzione in lavorazione");
        stampaMenu();
    }

    private void gestisciEsci() {
        System.out.println("5");
        log.info("\n[i] Sto chiudendo il programma, ciao ciao!");
        aggiornaStatoControlli(false);
        creaDepositoButton.setEnabled(false);
        frame.dispose();
    }

    private void aggiornaStatoControlli(boolean abilitati) {
        modelloField.setEnabled(abilitati);
        matricolaField.setEnabled(abilitati);
        annoCostruzioneField.setEnabled(abilitati);
        matricolaRimuoviField.setEnabled(abilitati);
        visualizzaButton.setEnabled(abilitati);
        aggiungiButton.setEnabled(abilitati);
        rimuoviButton.setEnabled(abilitati);
        cercaButton.setEnabled(abilitati);
        esciButton.setEnabled(abilitati);
    }
}