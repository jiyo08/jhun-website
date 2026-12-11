package scholarmatch.model;

import java.util.Objects;

/** Immutable applicant record used by the ScholarMatch prototype. */
public final class Applicant {
    private final String applicantId;
    private final String name;
    private final String school;
    private final String yearLevel;
    private final double academicRating;
    private final double householdIncome;

    public Applicant(String applicantId, String name, String school, String yearLevel,
                     double academicRating, double householdIncome) {
        this.applicantId = requireText(applicantId, "Applicant ID");
        this.name = requireText(name, "Name");
        this.school = requireText(school, "School");
        this.yearLevel = requireText(yearLevel, "Year level");
        if (!Double.isFinite(academicRating) || academicRating < 0 || academicRating > 100)
            throw new IllegalArgumentException("Academic rating must be a finite value from 0 to 100.");
        if (!Double.isFinite(householdIncome) || householdIncome < 0)
            throw new IllegalArgumentException("Annual household income must be a finite, nonnegative amount.");
        this.academicRating = academicRating;
        this.householdIncome = householdIncome;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }

    public String getApplicantId() { return applicantId; }
    public String getName() { return name; }
    public String getSchool() { return school; }
    public String getYearLevel() { return yearLevel; }
    public double getAcademicRating() { return academicRating; }
    public double getHouseholdIncome() { return householdIncome; }

    @Override public boolean equals(Object o) {
        if (!(o instanceof Applicant)) return false;
        Applicant a = (Applicant) o;
        return applicantId.equals(a.applicantId);
    }
    @Override public int hashCode() { return Objects.hash(applicantId); }
    @Override public String toString() { return applicantId + " — " + name; }
}
