package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.HolidayRequest;
import com.peopledesk.hrms.dto.HolidayResponse;
import com.peopledesk.hrms.entity.Holiday;
import com.peopledesk.hrms.exception.ResourceNotFoundException;
import com.peopledesk.hrms.repository.HolidayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HolidayService {

    private final HolidayRepository holidays;

    @Transactional(readOnly = true)
    public List<HolidayResponse> findAll() {
        return holidays.findAllByOrderByDateAsc().stream().map(HolidayResponse::from).toList();
    }

    public HolidayResponse create(HolidayRequest req) {
        Holiday h = new Holiday();
        copy(h, req);
        return HolidayResponse.from(holidays.save(h));
    }

    public HolidayResponse update(Long id, HolidayRequest req) {
        Holiday h = find(id);
        copy(h, req);
        return HolidayResponse.from(h);
    }

    public void delete(Long id) {
        holidays.delete(find(id));
    }

    private void copy(Holiday h, HolidayRequest req) {
        h.setName(req.name().trim());
        h.setDate(req.date());
        h.setType(req.type());
    }

    private Holiday find(Long id) {
        return holidays.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday " + id + " not found"));
    }
}
