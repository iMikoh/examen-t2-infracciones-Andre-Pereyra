package edu.pe.cibertec.infracciones;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Vehiculo;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InfractorServiceImpl - Unit test")
public class InfractorServiceImplTest {

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private InfractorServiceImpl infractorService;

    @Test
    @DisplayName("Debe retornar 545.00 para un infractor con 1 multa pendiente y 1 vencida")
    void debeCalcularDeudaExitosamente() {
        Long id = 1L;
        Multa m1 = new Multa();
        m1.setMonto(200.0);
        m1.setEstado(EstadoMulta.PENDIENTE);

        Multa m2 = new Multa();
        m2.setMonto(300.0);
        m2.setEstado(EstadoMulta.VENCIDA);

        when(infractorRepository.existsById(id)).thenReturn(true);
        when(multaRepository.findByInfractor_Id(id)).thenReturn(List.of(m1, m2));

        Double result = infractorService.calcularDeuda(id);

        assertEquals(545.0, result);
        verify(multaRepository, times(1)).findByInfractor_Id(id);
    }
    @Test
    @DisplayName("Debe desasignar vehículo exitosamente cuando NO hay multas pendientes")
    void debeDesasignarVehiculoExitosamente() {

        Long infId = 1L;
        Long vehId = 1L;

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(vehId);

        Infractor infractor = new Infractor();
        infractor.setId(infId);
        infractor.setVehiculos(new java.util.ArrayList<>(java.util.List.of(vehiculo)));

        when(infractorRepository.findById(infId)).thenReturn(java.util.Optional.of(infractor));
        when(vehiculoRepository.findById(vehId)).thenReturn(java.util.Optional.of(vehiculo));
        when(multaRepository.findByVehiculo_IdAndEstado(vehId, EstadoMulta.PENDIENTE))
                .thenReturn(java.util.Collections.emptyList());


        infractorService.desasignarVehiculo(infId, vehId);

        assertTrue(infractor.getVehiculos().isEmpty(), "El vehículo debería haber sido removido");
        verify(infractorRepository, times(1)).save(infractor);
    }
}
