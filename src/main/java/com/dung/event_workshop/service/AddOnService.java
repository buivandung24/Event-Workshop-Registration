package com.dung.event_workshop.service;

import com.dung.event_workshop.dto.AddOnDto;
import com.dung.event_workshop.entity.AddOn;
import com.dung.event_workshop.repository.AddOnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddOnService {

    private final AddOnRepository addOnRepository;

    public List<AddOn> getAllAddOns() {
        return addOnRepository.findAll();
    }

    public List<AddOn> findAddOnsByIds(List<Long> addOnIds) {
        if (addOnIds == null || addOnIds.isEmpty()) {
            return List.of();
        }
        return addOnRepository.findAllById(addOnIds);
    }

    public List<AddOnDto> convertToDto(List<AddOn> addOns) {
        return addOns.stream()
                .map(addOn -> AddOnDto.builder()
                        .id(addOn.getId())
                        .name(addOn.getName())
                        .price(addOn.getPrice())
                        .description(addOn.getDescription())
                        .selected(true)
                        .build())
                .collect(Collectors.toList());
    }
}