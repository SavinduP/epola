package lk.epola.matching.dto;

import java.time.LocalDate;

public record AppearanceCount(Long sellerId, LocalDate date, long count) {
}
