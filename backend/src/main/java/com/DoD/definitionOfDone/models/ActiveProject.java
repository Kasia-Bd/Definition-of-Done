package com.DoD.definitionOfDone.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "active_project",
        uniqueConstraints = @UniqueConstraint(columnNames = {"activeProjectName", "iduser"}))
@AllArgsConstructor
@NoArgsConstructor
public class ActiveProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long activeProjectId;

    @Column(nullable = false)
    private String activeProjectName;

    @OneToMany(mappedBy = "activeProject")
    private List<SentenceChosen> sentencesChosen;

    @ManyToOne
    @JoinColumn(name = "iduser", nullable = false)
    private User user;

    public void addSentencesChosen(SentenceChosen sentenceChosen) {
        sentencesChosen.add(sentenceChosen);
        sentenceChosen.setActiveProject(this);
    }

    public void removeSentencesChosen(SentenceChosen sentenceChosen) {
        sentencesChosen.remove(sentenceChosen);
        sentenceChosen.setActiveProject(null);
    }
}
