package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.PriceListDto;

import java.util.List;

public interface PriceListService {
    PriceListDto createPriceList(PriceListDto priceListDto);
    PriceListDto getPriceListById(Long priceListId);
    List<PriceListDto> getAllPriceLists();
    PriceListDto updatePriceList(Long priceListId, PriceListDto updatedPriceList);
    void deletePriceList(Long priceListId);
}
