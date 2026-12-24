package com.sosi.treatments.service;

import com.sosi.treatments.client.UserClient;
import com.sosi.treatments.exception.ResourceNotFoundException;
import com.sosi.treatments.repository.MedicamentRepository;
import com.sosi.treatments.repository.TraitementRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TraitementServiceTest {
    @Test
    void findByIdThrowsWhenTreatmentDoesNotExist() {
        TraitementRepository repository = mock(TraitementRepository.class);
        when(repository.findById(42L)).thenReturn(Optional.empty());
        TraitementService service = new TraitementService(repository, mock(MedicamentRepository.class), mock(UserClient.class));

        assertThrows(ResourceNotFoundException.class, () -> service.findById(42L));
    }
}
