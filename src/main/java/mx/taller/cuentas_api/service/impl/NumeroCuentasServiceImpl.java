package mx.taller.cuentas_api.service.impl;


import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import mx.taller.cuentas_api.service.NumeroCuentaService;

@Service 
public class NumeroCuentasServiceImpl implements NumeroCuentaService{
    private final AtomicLong contador = new AtomicLong(/* initialValue: */ 1_000_000_000l);

    public String siguiente(){
        return Long.toString(contador.getAndIncrement());
    }
    
}
