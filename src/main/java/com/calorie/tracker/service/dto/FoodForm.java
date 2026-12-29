package com.calorie.tracker.service.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.stream.Stream;

/** Nutritional values are per 100 g. */
@Data
public class FoodForm {

    private static final BigDecimal MAX_MACRO_SUM = BigDecimal.valueOf(100);

    @NotNull(message = "Besin adı gereklidir.")
    @Size(min = 2, max = 100, message = "Besin adı 2-100 karakter arasında olmalıdır.")
    private String name;

    @NotNull(message = "Kalori gereklidir.")
    @Min(value = 0, message = "Kalori 0-900 arasında olmalıdır.")
    @Max(value = 900, message = "Kalori 0-900 arasında olmalıdır.")
    private Integer calories;

    @NotNull(message = "Protein gereklidir.")
    @DecimalMin(value = "0", message = "Protein 0-100 gram arasında olmalıdır.")
    @DecimalMax(value = "100", message = "Protein 0-100 gram arasında olmalıdır.")
    private BigDecimal protein;

    @NotNull(message = "Karbonhidrat gereklidir.")
    @DecimalMin(value = "0", message = "Karbonhidrat 0-100 gram arasında olmalıdır.")
    @DecimalMax(value = "100", message = "Karbonhidrat 0-100 gram arasında olmalıdır.")
    private BigDecimal carbs;

    @NotNull(message = "Yağ gereklidir.")
    @DecimalMin(value = "0", message = "Yağ 0-100 gram arasında olmalıdır.")
    @DecimalMax(value = "100", message = "Yağ 0-100 gram arasında olmalıdır.")
    private BigDecimal fat;

    /** Trims before validation so that padding cannot satisfy the minimum length. */
    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    @AssertTrue(message = "Protein, karbonhidrat ve yağ toplamı 100 gramı aşamaz.")
    public boolean isMacroSumWithinLimit() {
        if (protein == null || carbs == null || fat == null) {
            return true;
        }
        return Stream.of(protein, carbs, fat).reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(MAX_MACRO_SUM) <= 0;
    }
}
