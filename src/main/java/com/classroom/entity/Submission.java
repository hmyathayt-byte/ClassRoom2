package com.classroom.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * A student's answer for one assignment.
 * status is "SUBMITTED" or "GRADED".
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "submissions")
public class Submission {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "assignment_id")
    private Integer assignmentId;

    @Column(name = "student_id")
    private Integer studentId;

    @Lob
    @Column(name = "answer")
    private String answer;

    @Column(name = "marks")
    private Integer marks;

    /**
     * Teacher-selected letter grade: A, B, C or D.
     */
    @Column(name = "grade", length = 1)
    private String grade;

    @Column(name = "status")
    private String status = "SUBMITTED";

    @Column(name = "submitted_date")
    private String submittedDate;

    /**
     * Any file uploaded by the student.
     */
    @Column(name = "file_name")
    private String fileName;

    @Column(name = "stored_file_name")
    private String storedFileName;

    @Column(name = "file_content_type")
    private String fileContentType;
}
