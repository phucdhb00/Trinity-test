package trinity.oppe_be.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trinity.oppe_be.domain.entity.Promotion;
import trinity.oppe_be.domain.repository.PromotionRepository;
import trinity.oppe_be.dto.request.CreatePromotionRequest;
import trinity.oppe_be.dto.response.PromotionDto;
import trinity.oppe_be.exception.PromotionNotFoundException;
import trinity.oppe_be.service.interfaces.IPromotionService;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService implements IPromotionService {

    private final PromotionRepository promotionRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<PromotionDto> listAll() {
        return promotionRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PromotionDto getById(Long id) {
        return promotionRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new PromotionNotFoundException(id));
    }

    @Transactional
    public PromotionDto create(CreatePromotionRequest req) {
        String configJson;
        try {
            configJson = objectMapper.writeValueAsString(req.getConfig());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid config JSON", e);
        }
        Promotion promotion = Promotion.builder()
                .type(req.getType())
                .description(req.getDescription())
                .config(configJson)
                .active(true)
                .build();
        return toDto(promotionRepository.save(promotion));
    }

    @Transactional
    public void delete(Long id) {
        Promotion p = promotionRepository.findById(id)
                .orElseThrow(() -> new PromotionNotFoundException(id));
        p.setActive(false);
        promotionRepository.save(p);
    }

    private PromotionDto toDto(Promotion p) {
        Map<String, Object> configMap;
        try {
            configMap = objectMapper.readValue(p.getConfig(), new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Could not parse config for promotion {}: {}", p.getId(), p.getConfig());
            configMap = Map.of();
        }
        return PromotionDto.builder()
                .id(p.getId())
                .type(p.getType())
                .description(p.getDescription())
                .config(configMap)
                .active(p.isActive())
                .build();
    }
}
