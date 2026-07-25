package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.PriceListDto;
import rs.ac.bg.fon.backend.entities.Exam;
import rs.ac.bg.fon.backend.entities.PriceList;

public class PriceListMapper {
    public static PriceListDto mapToPriceListDto(PriceList priceList){
        return new PriceListDto(
                priceList.getId(),
                priceList.getExam().getId(),
                priceList.getPrice(),
                priceList.getStartDate(),
                priceList.getEndDate(),
                priceList.getActive());
    }

    public static PriceList mapToPriceList(PriceListDto priceListDto, Exam exam){
        return new PriceList(
                priceListDto.getId(),
                exam,
                priceListDto.getPrice(),
                priceListDto.getStartDate(),
                priceListDto.getEndDate(),
                priceListDto.getActive());
    }
}
