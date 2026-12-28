package io.github.dleoni04;


import io.github.dleoni04.exceptions.MatricolaNonValidaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {
    static void main(String[] args) {

        // Istanze di oggetti utili per il resto del programma
        Scanner scan = new Scanner(System.in);
        Logger log = LoggerFactory.getLogger(Main.class);

    // TODO Implementare un controllo per verificare se un file .json già esiste e chiedere all'utente se desidera caricare i dati nel json se presente
        System.out.println("==================================================");
        System.out.println("       GESTIONALE DEPOSITO - CONFIGURAZIONE       ");
        System.out.println("==================================================");
        System.out.println("Benvenuto nel tuo nuovo deposito! Iniziamo con la configurazione base:\n");

        System.out.print(" -> Inserisci il nome del deposito: ");
        String nomeDeposito = scan.nextLine();

        System.out.print(" -> Inserisci l'indirizzo del deposito: ");
        String indirizzoDeposito = scan.nextLine();

        // Creazione dell'oggetto Deposito
        Deposito deposito = new Deposito(nomeDeposito, indirizzoDeposito);
        try {
            GestioneDeposito.salvaSuFile(deposito);
        } catch (IOException e) {
            log.error("Errore nella creazione del deposito: ", e);
        }
        //System.out.println("\n[+] Deposito creato con successo!");
        log.info("Deposito creato con successo!");

        // Variabile booleana per richiedere continuamente la scelta all'utente
        boolean continua = true;

        while (continua) {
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
            String scelta = scan.nextLine();

            switch (scelta) {
                case "1":
                    try {
                        GestioneDeposito.stampaDeposito(deposito);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                case "2":
                    System.out.println("\n--- AGGIUNTA NUOVO TRENO ---");
                    System.out.print(" -> Inserisci il modello del treno: ");
                    String modello = scan.nextLine();
                    // TODO Scrivere un pattern più leggibile dall'utente
                    System.out.print(" -> Inserisci la matricola del treno (pattern da rispettare: [A-Z]{2}[0-9]{3}-[0-9]{3}): ");
                    String matricola = scan.nextLine();
                    // Controllo della matricola tramite espressione regolare
                    boolean matrValida = Pattern.matches("[A-Z]{2}[0-9]{3}-[0-9]{3}", matricola);
                    if (!matrValida) {
                        throw new MatricolaNonValidaException("La matricola inserita non rispetta il pattern indicato");
                    }

                    System.out.print(" -> Inserisci l'anno di costruzione del treno: ");
                    int annoCostruzione = Integer.parseInt(scan.nextLine());

                    Treno nuovoTreno = new Treno(modello, matricola, annoCostruzione);

                    try {
                        GestioneDeposito.aggiungiTreno(deposito, nuovoTreno);
                    } catch (IOException e) {
                        log.error("Errore nell'aggiornamento del file: ", e);
                    }
                    break;

                case "3":
                    System.out.println("Inserisci la matricola del treno che vuoi rimuovere dal deposito: ");
                    String matricolaDaRimuovere = scan.nextLine();
                    try {
                        GestioneDeposito.rimuoviTreno(deposito, matricolaDaRimuovere);
                    } catch (IOException e) {
                        log.error("Errore nell'aggiornamento del file: ", e);
                    }
                    break;

                case "4":
                    System.out.println("Inserisci la matricola del treno che vuoi cercare: ");
                    String matricolaDaCercare = scan.nextLine();

                    try {
                        GestioneDeposito.rimuoviTreno(deposito, matricolaDaCercare);
                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                case "5":
                    log.info("\n[i] Sto chiudendo il programma, ciao ciao!");
                    continua = false;
                    break;

                default:
                    log.info("\n[!] Scelta non valida, riprova!");
                    break;
            }
        }

        scan.close();
    }
}
