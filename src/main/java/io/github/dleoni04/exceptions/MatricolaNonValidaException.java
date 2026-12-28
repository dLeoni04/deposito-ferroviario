package io.github.dleoni04.exceptions;

public class MatricolaNonValidaException extends RuntimeException{
    public MatricolaNonValidaException (String message){
        super("La matricola inserita non rispetta il pattern indicato");
    }
}
