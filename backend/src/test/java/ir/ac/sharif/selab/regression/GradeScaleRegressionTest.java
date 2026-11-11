package ir.ac.sharif.selab.regression;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GradeScaleRegressionTest extends RegressionSupport {

    @Test
    void boundariesMapToTheSamePersianLetters() {
        assertThat(gradeScale.letterFor(20)).isEqualTo("الف");
        assertThat(gradeScale.letterFor(18)).isEqualTo("الف");
        assertThat(gradeScale.letterFor(17)).isEqualTo("ب");
        assertThat(gradeScale.letterFor(16)).isEqualTo("ب");
        assertThat(gradeScale.letterFor(15)).isEqualTo("ج");
        assertThat(gradeScale.letterFor(14)).isEqualTo("ج");
        assertThat(gradeScale.letterFor(13)).isEqualTo("د");
        assertThat(gradeScale.letterFor(12)).isEqualTo("د");
        assertThat(gradeScale.letterFor(11)).isEqualTo("ه");
        assertThat(gradeScale.letterFor(10)).isEqualTo("ه");
        assertThat(gradeScale.letterFor(9)).isEqualTo("و");
        assertThat(gradeScale.letterFor(0)).isEqualTo("و");
    }

    @Test
    void invalidValuesKeepTheirExistingLabels() {
        assertThat(gradeScale.letterFor(-1)).isEqualTo("نامعتبر");
        assertThat(gradeScale.letterFor(21)).isEqualTo("نامعتبر");
        assertThat(gradeScale.letterFor(null)).isNull();
    }
}
