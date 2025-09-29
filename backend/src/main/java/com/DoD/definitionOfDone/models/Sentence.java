package com.DoD.definitionOfDone.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "sentence")
@AllArgsConstructor
@NoArgsConstructor
public class Sentence implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sentenceId;

    @Column(length = 10000)
    private String content;

    @ManyToOne
    private SubCategory subCategory;

    @OneToMany(mappedBy = "sentence", cascade = CascadeType.ALL)
    private List<SentenceChosen> sentenceChosenList;

}
