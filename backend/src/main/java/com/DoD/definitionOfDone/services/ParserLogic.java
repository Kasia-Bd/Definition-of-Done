package com.DoD.definitionOfDone.services;

import lombok.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ParserLogic {


    public List<Part> execute(String sentence){

        List<Part> parts = new ArrayList<>();

        // create a treemap of opening bracket and closing bracket
        TreeMap<Integer, Character> positionsOfChar = collectOpenBrackets(sentence);
        TreeMap<Integer, Character> positionsOfCharClosed = collectClosedBrackets(sentence);

        // create a map of <bracket, List of positions of closing bracket>
        HashMap<Character, List<Integer>> hmBrackets = groupByClosedBracket(positionsOfCharClosed);

        // match opening brackets with closing bracket and create part
        parts = createParts(positionsOfChar, hmBrackets, sentence);

        // find parts of the text which are not in the brackets
        parts = findConstants(parts, sentence, false, -1);

        parts = createNestedParts(parts);
        return parts;
    }

    // create nested parts and delete repetition
    private List<Part> createNestedParts(List<Part> parts){


        for (int i = parts.size() - 1; i >= 1; i--){
            Part part = parts.get(i);
            Part previousPart = parts.get(i - 1);
            if (part.getText().contains(previousPart.getText())){
                parts.get(i).addNestedPart(previousPart);

                // find constants in inner
                int beginIndex = parts.get(i).getOpeningIndex();
                List<Part> partsAll = findConstants(parts.get(i).getPartsNested(), parts.get(i).getText(), true, beginIndex);
                partsAll.sort(Comparator.comparingInt(Part::getOpeningIndex));
                parts.get(i).setPartsNested(partsAll);

            }
        }

        for (int i = parts.size() - 1; i >= 1; i--){
            Part part = parts.get(i);
            Part previousPart = parts.get(i - 1);
            if (part.getText().contains(previousPart.getText())){
                parts.remove(previousPart);
            }
        }

        return parts;
    }

    private List<Part> findConstants(List<Part> parts, String sentence, boolean isInner, int beginIndex){
        String value = sentence;


        for (int i = parts.size()-1; i >= 0; i--){
            value = value.replace(parts.get(i).getText(), "");
        }

        String partsConstants = value.trim().replaceAll("\\s{2,}","*");
        String[] partsConstantsSplitted = partsConstants.split("\\*");
        for (int k = 0; k < partsConstantsSplitted.length; k++){

            if (!isInner) {
                Part part = new Part('C',
                        sentence.indexOf(partsConstantsSplitted[k]),
                        sentence.indexOf(partsConstantsSplitted[k]) + partsConstantsSplitted[k].length() - 1,
                        partsConstantsSplitted[k]);
                parts.add(part);
            } else {
                Part part = new Part('C',
                        beginIndex + sentence.indexOf(partsConstantsSplitted[k]),
                        beginIndex + sentence.indexOf(partsConstantsSplitted[k]) + partsConstantsSplitted[k].length() - 1,
                        partsConstantsSplitted[k]);
                parts.add(part);
            }

        }
        return parts;
    }

    // create a treemap of positions of opening brackets
    private TreeMap<Integer, Character> collectOpenBrackets(String text){
        char[] tab = text.toCharArray();
        TreeMap<Integer, Character> positionsOfChar = new TreeMap<>();
        for (int i = 0; i < tab.length; i++){
            if (tab[i] == '[' || tab[i] == '(' || tab[i] == '{' || tab[i] == '<'){
                positionsOfChar.put(i, tab[i]);
            }
        }
        return positionsOfChar;
    }

    // create a treemap of positions of closing brackets
    private TreeMap<Integer, Character> collectClosedBrackets(String text){
        char[] tab = text.toCharArray();
        TreeMap<Integer, Character> positionsOfCharClosed = new TreeMap<>();
        for (int i = 0; i < text.length(); i++){
            if ( tab[i] == ']' || tab[i] == ')' || tab[i] == '}' || tab[i] == '>'){
                positionsOfCharClosed.put(i, tab[i]);
            }
        }
        return positionsOfCharClosed;
    }


    // create a map of <bracket, List of positions of closing bracket>
    private HashMap<Character, List<Integer>> groupByClosedBracket(TreeMap<Integer, Character> positionsOfCharClosed){
        HashMap<Character, List<Integer>> hmBrackets= new HashMap<>();
        for (Integer key: positionsOfCharClosed.keySet()){
            Character bracket = positionsOfCharClosed.get(key);
            if (!hmBrackets.containsKey(bracket)){
                ArrayList<Integer> al = new ArrayList<>();
                al.add(key);
                hmBrackets.put(bracket, al);
            } else {
                hmBrackets.get(bracket).add(key);
            }
        }
        return hmBrackets;
    }

    // match opening brackets with closing bracket and create part
    private List<Part> createParts(TreeMap<Integer, Character> positionsOfChar,
                            HashMap<Character, List<Integer>> hmBrackets,
                            String text){

        List<Part> parts = new ArrayList<>();

        // go through opening brackets from the end to the beginning
        for (Integer key2: positionsOfChar.descendingKeySet()){
            char bracket = positionsOfChar.get(key2);

            // find matching closing bracket for current open bracket
            char bracketClosing = checkBrackets(bracket);

            // get all positions of closing brackets, sort in ascending order
            List<Integer> alForBracket = hmBrackets.get(bracketClosing);
            Collections.sort(alForBracket);

            for (int i = 0; i < alForBracket.size(); i++){
                // find the first closing bracket that has index larger than the opening bracket
                if (alForBracket.get(i) > key2){
                    // get the text between the brackets and create part
                    String textPart = text.substring(key2, alForBracket.get(i) + 1);
                    Part part = new Part(bracketClosing, key2, alForBracket.get(i), textPart);

                    parts.add(part);
                    alForBracket.remove(i);
                    break;
                }
            }

        }

        return parts;
    }

    private char checkBrackets(char bracket){
        char bracketClosing = 'x';
        if (bracket == '('){
            bracketClosing = ')';
        } else if (bracket == '['){
            bracketClosing = ']';
        } else if (bracket == '{'){
            bracketClosing = '}';
        } else if (bracket == '<'){
            bracketClosing = '>';
        }
        return bracketClosing;
    }

    @RequiredArgsConstructor
    @Getter
    @Setter
    @ToString
    public static class Part {
        private final char bracketType;
        private final int openingIndex;
        private final int closingIndex;
        private final String text;
        private boolean isOptional = isOptional();
        private List<Part> partsNested = new ArrayList<>();

        public boolean isOptional(){
            if (this.bracketType == ']'){
                return true;
            }
            return false;
        }

        public void addNestedPart(Part part){
            this.partsNested.add(part);
        }

        public void setPartsNested(List<Part> partsAll) {
            this.partsNested = partsAll;
        }
    }



}
