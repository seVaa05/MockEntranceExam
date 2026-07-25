package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.PriceListDto;
import rs.ac.bg.fon.backend.entities.Exam;
import rs.ac.bg.fon.backend.entities.PriceList;
import rs.ac.bg.fon.backend.mapper.PriceListMapper;
import rs.ac.bg.fon.backend.repository.ExamRepository;
import rs.ac.bg.fon.backend.repository.PriceListRepository;
import rs.ac.bg.fon.backend.services.PriceListService;

import java.util.List;

@Service
public class PriceListServiceImpl implements PriceListService {

    private final PriceListRepository priceListRepository;
    private final ExamRepository examRepository;

    public PriceListServiceImpl(PriceListRepository priceListRepository, ExamRepository examRepository) {
        this.priceListRepository = priceListRepository;
        this.examRepository = examRepository;
    }

    @Override
    @Transactional
    public PriceListDto createPriceList(PriceListDto priceListDto) {
        Exam exam = getExam(priceListDto.getExamId());
        PriceList savedPriceList = priceListRepository.save(PriceListMapper.mapToPriceList(priceListDto, exam));
        return PriceListMapper.mapToPriceListDto(savedPriceList);
    }

    @Override
    @Transactional(readOnly = true)
    public PriceListDto getPriceListById(Long priceListId) {
        return priceListRepository.findById(priceListId)
                .map(PriceListMapper::mapToPriceListDto)
                .orElseThrow(() -> new EntityNotFoundException("Price list not found with id: " + priceListId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceListDto> getAllPriceLists() {
        return priceListRepository.findAll()
                .stream()
                .map(PriceListMapper::mapToPriceListDto)
                .toList();
    }

    @Override
    @Transactional
    public PriceListDto updatePriceList(Long priceListId, PriceListDto updatedPriceList) {
        if (!priceListRepository.existsById(priceListId)) {
            throw new EntityNotFoundException("Price list not found with id: " + priceListId);
        }

        updatedPriceList.setId(priceListId);
        Exam exam = getExam(updatedPriceList.getExamId());
        PriceList savedPriceList = priceListRepository.save(PriceListMapper.mapToPriceList(updatedPriceList, exam));
        return PriceListMapper.mapToPriceListDto(savedPriceList);
    }

    @Override
    @Transactional
    public void deletePriceList(Long priceListId) {
        if (!priceListRepository.existsById(priceListId)) {
            throw new EntityNotFoundException("Price list not found with id: " + priceListId);
        }
        priceListRepository.deleteById(priceListId);
    }

    private Exam getExam(Long examId) {
        return examRepository.findById(examId)
                .orElseThrow(() -> new EntityNotFoundException("Exam not found with id: " + examId));
    }
}
