package ir.ac.sharif.selab.service;

import org.springframework.stereotype.Component;

@Component
public class GradeScale {

    public String letterFor(Integer grade) {
        if (grade == null) {
            return null;
        }
        if (grade < 0) {
            return "نامعتبر";
        }
        if (grade > 20) {
            return "نامعتبر";
        }
        if (grade >= 18) {
            return "الف";
        } else if (grade >= 16) {
            return "ب";
        } else if (grade >= 14) {
            return "ج";
        } else if (grade >= 12) {
            return "د";
        } else if (grade >= 10) {
            return "ه";
        } else {
            return "و";
        }
    }
}
