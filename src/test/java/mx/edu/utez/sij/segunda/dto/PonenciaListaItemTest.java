package mx.edu.utez.sij.segunda.dto;

import mx.edu.utez.sij.segunda.model.EstadoPonencia;
import mx.edu.utez.sij.segunda.model.EstadoToca;
import mx.edu.utez.sij.segunda.model.Ponencia;
import mx.edu.utez.sij.segunda.model.Toca;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PonenciaListaItemTest {

    @Test
    void muestraTocaFinalizadaCuandoYaFueResuelta() {
        Ponencia ponencia = new Ponencia();
        ponencia.setEstado(EstadoPonencia.PROGRAMADA);
        Toca toca = new Toca();
        toca.setEstado(EstadoToca.RESUELTA);

        PonenciaListaItem item = new PonenciaListaItem(ponencia, toca);

        assertEquals("Toca finalizada", item.getEstadoEtiqueta());
    }

    @Test
    void mantieneProgramadaSiLaTocaNoEstaResuelta() {
        Ponencia ponencia = new Ponencia();
        ponencia.setEstado(EstadoPonencia.PROGRAMADA);
        Toca toca = new Toca();
        toca.setEstado(EstadoToca.EN_PONENCIA);

        PonenciaListaItem item = new PonenciaListaItem(ponencia, toca);

        assertEquals("Programada", item.getEstadoEtiqueta());
    }
}
