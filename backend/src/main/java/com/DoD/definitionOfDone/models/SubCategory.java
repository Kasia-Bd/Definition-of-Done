package com.DoD.definitionOfDone.models;


import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "sub_category")
@AllArgsConstructor
@NoArgsConstructor
public class SubCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long subCategoryId;

    private String subCategoryName;

    @ManyToOne
    private Category category;

    @OneToMany(mappedBy = "subCategory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sentence> sentences;

    public SubCategory(Long subCategoryId, String subCategoryName, Category category) {
        this.subCategoryId = subCategoryId;
        this.subCategoryName = subCategoryName;
        this.category = category;
    }

    public void addSentence(Sentence sentence){
        sentences.add(sentence);
        sentence.setSubCategory(this);
    }

    public void removeSentence(Sentence sentence){
        sentences.remove(sentence);
        sentence.setSubCategory(null);
    }
}
