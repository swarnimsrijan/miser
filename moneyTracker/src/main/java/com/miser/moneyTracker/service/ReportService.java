package com.miser.moneyTracker.service;

import java.time.LocalDate;

public interface ReportService {

    byte[] csv(LocalDate from, LocalDate to);

    byte[] excel(LocalDate from, LocalDate to);

    byte[] pdf(LocalDate from, LocalDate to);
}
