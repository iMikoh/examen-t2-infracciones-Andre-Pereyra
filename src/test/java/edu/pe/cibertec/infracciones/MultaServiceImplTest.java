package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.service.impl.MultaServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MultaServiceImpl - Unit test")
public class MultaServiceImplTest {

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private InfractorRepository infractorRepository;

    @InjectMocks
    private MultaServiceImpl multaService;

    @Captor
    private ArgumentCaptor<Multa> multaCaptor;

    @Test
    @DisplayName("Debe transferir multa exitosamente al infractor B")
    void debeTransferirMultaExitosamente() {
        // GIVEN
        Long multaId = 1L;
        Long infractorBId = 2L;

        Infractor infractorB = new Infractor();
        infractorB.setId(infractorBId);
        infractorB.setBloqueado(false);

        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findById(multaId)).thenReturn(Optional.of(multa));
        when(infractorRepository.findById(infractorBId)).thenReturn(Optional.of(infractorB));

        // WHEN
        multaService.transferirMulta(multaId, infractorBId);

        // THEN
        assertEquals(infractorB, multa.getInfractor(), "La multa debería estar asignada al infractor B");
        verify(multaRepository, times(1)).save(multa);
    }

    @Test
    @DisplayName("Escenario avanzado con ArgumentCaptor y Verify")
    void escenarioAvanzadoTransferenciaFallida() {
        Long multaId = 1L;
        Long infractorBId = 2L;

        Infractor infractorB = new Infractor();
        infractorB.setId(infractorBId);
        infractorB.setBloqueado(true);

        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findById(multaId)).thenReturn(Optional.of(multa));
        when(infractorRepository.findById(infractorBId)).thenReturn(Optional.of(infractorB));
        assertThrows(edu.pe.cibertec.infracciones.exception.InfractorBloqueadoException.class, () -> {
            multaService.transferirMulta(multaId, infractorBId);
        });
        verify(multaRepository, never()).save(any(Multa.class));
    }
}