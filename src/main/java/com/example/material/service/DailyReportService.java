package com.example.material.service;

import com.example.material.dto.DailyReportDTO;
import java.time.LocalDate;
import java.util.List;

public interface DailyReportService {
    DailyReportDTO generateDailyReport(LocalDate date);
    List<DailyReportDTO> generateDailyReportRange(LocalDate startDate, LocalDate endDate);
}