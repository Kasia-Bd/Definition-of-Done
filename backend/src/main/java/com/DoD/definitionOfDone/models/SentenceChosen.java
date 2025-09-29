package com.DoD.definitionOfDone.models;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.io.Serializable;
@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class SentenceChosen implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sentenceChosenId;


    @Column(length = 10000)
    private String content;

    @ManyToOne
    private ActiveProject activeProject;

    @Column(columnDefinition = "TEXT")
    @Basic(fetch = FetchType.EAGER)
    private String jsonContent;

    @ManyToOne(optional = true)
    @JoinColumn(name = "sentence_id", nullable = true)
    private Sentence sentence;

}
