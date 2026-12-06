package io.github.pedrosgorla.icompras.pedidos.exception;

public class ItemNaoEncontradoException extends RuntimeException{
    public ItemNaoEncontradoException(String message){
        super(message);
    }
}
