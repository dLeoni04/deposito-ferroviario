package io.github.dleoni04;



import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;



public class GestioneDeposito {

    private static final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final File f = new File("deposito.json");
    static Logger log = LoggerFactory.getLogger(GestioneDeposito.class);

    private GestioneDeposito() {}

   public static void stampaDeposito(Deposito d) throws IOException {
        if (d.getTreni().isEmpty()) {
            log.warn("[!] Deposito vuoto.");
        } else {
            String json = mapper.writeValueAsString(d);
            log.info("Ecco il deposito con tutti i suoi treni: ");
            System.out.println(json);

        }
   }

   public static void aggiungiTreno(Deposito d, Treno t) throws IOException {
        if (d == null || d.getTreni() == null) {
            log.warn("Deposito vuoto");
        }
        if (d.getTreni().containsKey(t.getMatricola())) {
            System.out.println("Treno già presente in deposito");
        }
        d.getTreni().put(t.getMatricola(), t);
        mapper.writeValue(f,d);
        log.info("Treno aggiunto con successo!");
   }


  public static void rimuoviTreno(Deposito d, String matr) throws IOException {
      if (d.getTreni().containsKey(matr)) {
          d.getTreni().remove(matr);
          mapper.writeValue(f,d);
          log.info("Treno rimosso con successo!");
      } else {
          log.warn("Treno in deposito non trovato!");
      }
  }


    public static void cercaTreno(Deposito d, String matricola) {
        if (d.getTreni().containsKey(matricola)) {
            log.info("Trovato il seguente treno");
            d.getTreni().get(matricola);
        } else {
            log.warn("Treno in deposito non trovato!");
        }    
    }

    public static void salvaSuFile(Deposito d) throws IOException {
        if (d == null) {
            throw new IllegalArgumentException("Creazione del file non riuscita");
        }
        mapper.writeValue(f, d);
    }

}
