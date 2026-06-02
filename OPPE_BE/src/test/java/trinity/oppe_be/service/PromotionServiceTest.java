package trinity.oppe_be.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Promotion;
import trinity.oppe_be.domain.enums.PromotionType;
import trinity.oppe_be.domain.repository.PromotionRepository;
import trinity.oppe_be.dto.request.CreatePromotionRequest;
import trinity.oppe_be.dto.response.PromotionDto;
import trinity.oppe_be.exception.PromotionNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private PromotionRepository promotionRepository;

    private PromotionService service;

    @BeforeEach
    void setUp() {
        service = new PromotionService(promotionRepository, new ObjectMapper());
    }

    @Test
    void listAll_parsesJsonConfigIntoMap() {
        when(promotionRepository.findAll()).thenReturn(List.of(
                promotion(1L, PromotionType.PERCENTAGE_DISCOUNT, "Ten percent off", "{\"discountPercent\":10}", true),
                promotion(2L, PromotionType.BUY_X_GET_Y, "Buy 2 Get 1", "not-json", false)
        ));

        List<PromotionDto> result = service.listAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getConfig()).containsEntry("discountPercent", 10);
        assertThat(result.get(1).getConfig()).isEmpty();
    }

    @Test
    void getById_returnsDto_whenPromotionExists() {
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(
                promotion(1L, PromotionType.VIP_DISCOUNT, "VIP only", "{\"discountPercent\":5}", true)
        ));

        PromotionDto result = service.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo(PromotionType.VIP_DISCOUNT);
    }

    @Test
    void getById_throws_whenPromotionDoesNotExist() {
        when(promotionRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(77L))
                .isInstanceOf(PromotionNotFoundException.class);
    }

    @Test
    void create_serializesConfigAndSavesActivePromotion() {
        CreatePromotionRequest request = new CreatePromotionRequest();
        request.setType(PromotionType.PERCENTAGE_DISCOUNT);
        request.setDescription("Ten percent off");
        request.setConfig(Map.of("discountPercent", 10));

        when(promotionRepository.save(any(Promotion.class))).thenAnswer(invocation -> {
            Promotion promotion = invocation.getArgument(0);
            promotion.setId(9L);
            return promotion;
        });

        PromotionDto result = service.create(request);

        ArgumentCaptor<Promotion> captor = ArgumentCaptor.forClass(Promotion.class);
        verify(promotionRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isTrue();
        assertThat(captor.getValue().getConfig()).isEqualTo("{\"discountPercent\":10}");
        assertThat(result.getId()).isEqualTo(9L);
    }

    @Test
    void delete_marksPromotionInactiveAndPersistsIt() {
        Promotion promotion = promotion(3L, PromotionType.VIP_DISCOUNT, "VIP only", "{\"discountPercent\":5}", true);
        when(promotionRepository.findById(3L)).thenReturn(Optional.of(promotion));

        service.delete(3L);

        ArgumentCaptor<Promotion> captor = ArgumentCaptor.forClass(Promotion.class);
        verify(promotionRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    private Promotion promotion(Long id, PromotionType type, String description, String config, boolean active) {
        return Promotion.builder()
                .id(id)
                .type(type)
                .description(description)
                .config(config)
                .active(active)
                .build();
    }
}
