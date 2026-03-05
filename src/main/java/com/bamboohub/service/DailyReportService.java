package com.bamboohub.service;

import com.bamboohub.dto.DailyReportDTO;
import java.time.LocalDate;
import java.util.List;

public interface DailyReportService {
    DailyReportDTO generateDailyReport(LocalDate date);
    List<DailyReportDTO> generateDailyReportRange(LocalDate startDate, LocalDate endDate);
    DailyReportDTO generateWeeklyReport(LocalDate startDate, LocalDate endDate);
}



