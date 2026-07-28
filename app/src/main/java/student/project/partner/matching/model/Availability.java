package student.project.partner.matching.model;

/**
 * Fixed set of availability options. Using an enum instead of free text
 * means two students who are both "available weekends" always match
 * exactly - no typos, no "Weekend" vs "weekends" mismatches.
 */
public enum Availability {
    WEEKDAYS_MORNING,
    WEEKDAYS_AFTERNOON,
    WEEKDAYS_EVENING,
    WEEKENDS,
    FLEXIBLE_ANYTIME
}
