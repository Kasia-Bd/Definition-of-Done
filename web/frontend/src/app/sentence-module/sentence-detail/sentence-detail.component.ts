import {
  AfterViewInit,
  Component,
  ElementRef,
  Input,
  numberAttribute,
  OnInit, QueryList,
  ViewChild,
  ViewChildren,
  EventEmitter,
  Output
} from '@angular/core';
import { CommonModule, NgOptimizedImage } from '@angular/common';
import { NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SentenceDto } from '../../models/sentence-dto';
import { Part } from '../../models/part';
import { PartEdited } from '../../models/part-edited';
import { CustomEvent } from '../../models/custom-event';
import { SentenceChosenService } from "../../services/sentence-chosen.service";
import { SentenceChosen } from "../../models/sentence-chosen";
import { ActiveProject } from "../../models/active-project";
import { ActiveProjectService } from "../../services/active-project.service";
import { ActiveProjectDTO } from "../../models/active-project-dto";
import {SentenceChosenDTO} from "../../models/sentence-chosen-dto";
import {JsonParserService} from "../../services/json-parser.service";
import {UserService} from "../../services/user.service";
import {MatTooltipModule} from "@angular/material/tooltip";
import {MatButtonModule} from "@angular/material/button";

@Component({
  selector: 'app-sentence-detail',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, FormsModule, MatTooltipModule, MatButtonModule],
  templateUrl: './sentence-detail.component.html',
  styleUrl: './sentence-detail.component.css'
})
export class SentenceDetailComponent implements OnInit, AfterViewInit {
    // @ts-ignore
    @Input({transform: numberAttribute}) sentenceChosenId!: number | null = null;
    @Input() sentence!: SentenceDto | null;
    @Input() isUpdateMode: boolean = false;
    editedParts: PartEdited[] | null = [];
    @Input()
    set processedParts(value: string | undefined ){
      this._processedParts = this.jsonParserService.loadJson(value);
      console.log(this._processedParts);
      this.editedParts = this._processedParts;
    }
    get processedParts(): PartEdited[] | null{
      return this._processedParts;
    }
    activeProjectName: {name: string, id: string } | null = null;
    activeProject: ActiveProjectDTO | null = null;
    private _processedParts: PartEdited[] | null = [];
    @ViewChildren("hiddenText") hiddenTexts!: QueryList<ElementRef>;
    @ViewChildren("textArea") textAreas!: QueryList<ElementRef>;
    @Output() editCompleted = new EventEmitter<void>();
    currUserId: number = -1;


  constructor(
      private sentenceChosenService: SentenceChosenService,
      private activeProjectService: ActiveProjectService,
      private jsonParserService: JsonParserService,
      private userService: UserService
    ){}

    ngOnInit(){
      this.userService.getUserId().subscribe((userId: number | null) => {
        if (userId !== null) {
          this.currUserId = userId;
        }
      });

      if (this.sentence && !this.isUpdateMode){
        this.changeToPartsEdited();
      }
    }

     ngAfterViewInit() {
      this.adjustWidth();
     }

    adjustWidth(){
        if (this.hiddenTexts && this.textAreas){
          this.hiddenTexts.forEach((hiddenText, index) => {
              const width = hiddenText.nativeElement.offsetWidth + 30;
              const textArea = this.textAreas.toArray()[index]
              if (textArea){
                textArea.nativeElement.style.width = width + "px";
              }
            }
          )

        }
      }

    get previewSentence(): string {
       let sentence = this.getPreviewSentence();
       if (sentence.includes("%s")){
         // @ts-ignore
         if (this._processedParts[0] !== null){
           // @ts-ignore
           sentence = this._processedParts[0].text;
         }
       }
        return sentence;
      }

    addSentenceToProject(){
        this.getPreviewSentence();
        this.activeProjectName = this.activeProjectService.getActiveProject();
        // @ts-ignore
        //const encodedProjectName = encodeURIComponent(this.activeProjectName.name);

        if (this.activeProjectName !== null){
          this.activeProjectService.findActiveProjectByNameAndUser(this.activeProjectName.name, this.currUserId).subscribe({
            next: (activeProject: ActiveProjectDTO) => {
              this.activeProject = activeProject;

              const sentenceChosen = {
                content: this.getPreviewSentence(),
                activeProject: this.activeProject,
                jsonContent: JSON.stringify(this.editedParts),
                sentence: this.sentence
              }
              this.sentenceChosenService.createSentenceChosen(sentenceChosen).subscribe({
                next: (sentenceC: SentenceChosenDTO) => {
                  alert("Success adding sentence to active project");
                }, error: err => console.log(err)
              })

            }, error: (err: any) => console.log(err)
          })

        } else {
          alert("Choose active project!");
        }

    }



  updateSentence(){
    console.log("Edit sentence in active project")
    this.activeProjectName = this.activeProjectService.getActiveProject();
    // const encodedProjectName = encodeURIComponent(this.activeProjectName.name);
    if (this.activeProjectName !== null){
      this.activeProjectService.findActiveProjectByNameAndUser(this.activeProjectName.name, this.currUserId).subscribe({
        next: (activeProject: ActiveProjectDTO) => {
          this.activeProject = activeProject;

          let previewSentence = this.getPreviewSentence();
          if (previewSentence.includes("%s")){
            // @ts-ignore
            if (this._processedParts[0] !== null){
              // @ts-ignore
              previewSentence = this._processedParts[0].text;
            }
          }
          const sentenceChosen = {
            sentenceChosenId: this.sentenceChosenId,
            content: previewSentence,
            jsonContent: JSON.stringify(this.processedParts),
            sentence: this.sentence
          }

          this.sentenceChosenService.updateSentenceChosen(sentenceChosen).subscribe({
            next: (sentenceChosenDto: SentenceChosenDTO) => {

              this.editCompleted.emit();
            },
            error: (err: any) => console.log(err)
          })
        },
        error: (err) => console.log(err)
      })
    } else {
      alert("Choose active project")
    }
  }


    onCheckboxChange(part: PartEdited): void {
      const correspondingPart = this.editedParts?.find((p) => p.text === part.text);
      if (correspondingPart) {
        correspondingPart.included = part.included;
      }
    }

    getPreviewSentence(): string {
      const partsToUse = this.processedParts && this.processedParts.length > 0 ? this.processedParts : this.editedParts;
      return this.traverse(partsToUse).trim() + ".";
    }


   traverse(parts: PartEdited[] | null): string {
    if (parts === null) {
      return '';
    }
    return parts
      .filter(part => part.included)
      .map(part => {
        if (part.inputText && part.inputText.length > 0) {
          return this.replaceTextOption(part.inputText);
        }
        if (part.text && part.type === 'core') {
          return part.text;
        }
        if (part.text && part.text[0] === '[' && part.partsNested.length === 0) {
          return part.text.substring(1, part.text.length - 1);
        }
        if (part.type === 'all_options' && part.selectedOption) {
          if (this.checkIsNested(part.selectedOption.text)) {
            return this.traverse(part.selectedOption.partsNested);
          }
          return part.selectedOption.text;
        }
        if (part.type === 'all_options' && part.selectedOption === null &&
          ((part.bracketType === ')' || part.text[0] === '(') ||
            (part.bracketType === ']' || part.text[0] === '[')
          )) {
          return ' ';
        }
        if (part.type === 'all_options' && part.selectedOptions.length === 0
          && (part.bracketType === '}' || part.text[0] === '{')) {
          return ' ';
        }
        if (part.selectedOptions && part.selectedOptions.length > 0) {
          return part.selectedOptions
            .filter(option => option.included)
            .map(option => this.traverse([option]))
            .join(', ');
        }
        if (part.partsNested && part.partsNested.length > 0) {
          return this.traverse(part.partsNested);
        }
        return part.text || '';
      })
      .join(' ');

  }

   //   moveToSelectedOptions(item: any): void {
   //     if (item.leftOptions && item.leftOptions.length === 1) {
   //       const lastOption = item.leftOptions.pop(); // Remove the last element
   //       if (!item.selectedOptions) {
   //         item.selectedOptions = []; // Ensure selectedOptions exists
   //       }
   //       item.selectedOptions.push(lastOption); // Add it to selectedOptions
   //     }
   // }

    trackByOption(index: number, option: any): any {
        return option.id || option.text || index; // Use a unique identifier
    }

    private changeToPartsEdited(){
      // @ts-ignore
      for (let i = 0; i < this.sentence.parts.length; i++){
        // @ts-ignore
        const part = this.sentence.parts[i];
        this.checkPart(part, false, -1);
        if (part.partsNested && part.partsNested.length > 0){
              for (let j = 0; j < part.partsNested.length; j++){

                this.checkPart(part.partsNested[j], true, i);
              }
          }
        //console.log("Part edited: "  + JSON.stringify(this.editedParts[i], null, 2));

      }
    }

  // Method to replace brackets with ''
    replaceTextOption(value: string): string {
      if (!value) return value;
      value = value.replace(/(\w*)\s*\[.*?\]\s*(\w*)/g, (_, prefix, suffix) => `${prefix} ${suffix}`.trim());
      value = value.replace(/(\w*)\s*\{.*?\}\s*(\w*)/g, (_, prefix, suffix) => `${prefix} ${suffix}`.trim());
      value = value.replace(/(\w*)\s*\(.*?\}\s*(\w*)/g, (_, prefix, suffix) => `${prefix} ${suffix}`.trim());
      return value;
    }

    onRevertButton(part: PartEdited){
      if (!this.editedParts){
        return;
      }
       for (let i = 0; i < this.editedParts.length; i++){
         if (part.text === this.editedParts[i].text){
           this.editedParts[i].reverted = true;
           this.editedParts[i].selectedOptions = [];
           this.editedParts[i].leftOptions = JSON.parse(JSON.stringify(this.editedParts[i].options));
           this.editedParts[i].selectedOption = null;
           this.editedParts[i].inputText = '';
           break;
           }
         }
    }


    onSubOptionSelected(itemMain: PartEdited, pn: PartEdited, event: Event, bracketType: string): void {

      const target = event.target as HTMLSelectElement;
      const selectedOption = pn.options.find(option => option.text.includes(target.value.trim()));

      if (!selectedOption) {
        console.error('Selected option not found or invalid.');
        return;
      }
      if (!this.editedParts){
        return;
      }

       for (let i = 0; i < this.editedParts.length; i++){
         if (this.editedParts[i].text === itemMain.text){
           for (let j = 0; j < this.editedParts[i].partsNested.length; j++){
             if (this.editedParts[i].partsNested[j].text === pn.text){
                 if (bracketType === 'singleBracket' && selectedOption.partsNested && selectedOption.partsNested.length >= 1){
                   this.editedParts[i].partsNested[j].selectedOption = JSON.parse(JSON.stringify(selectedOption));
                   this.editedParts[i].reverted = false;

                 } else if (bracketType === 'multipleBracket'){
                   for (let k = 0; k < this.editedParts[i].partsNested[j].leftOptions.length; k++){

                     if (this.editedParts[i].partsNested[j].leftOptions[k].text === selectedOption.text && selectedOption.text !== ''){

                       this.editedParts[i].partsNested[j].selectedOptions.push(JSON.parse(JSON.stringify(this.editedParts[i].partsNested[j].leftOptions[k])));

                        // remove item from left options list
                        this.editedParts[i].partsNested[j].leftOptions.splice(k, 1);

                        // shuffle array to randomize
                        //this.shuffleArray(this.editedParts[i].partsNested[j].leftOptions);

                        this.editedParts[i].reverted = false;
                        break;
                       }
                     }
                   }
               }
             }
           break;
           }
         }
    }

  onRevertButtonSecondLevel(itemMain: PartEdited, pn: PartEdited){
    if (!this.editedParts){
      return;
    }
      for (let i = 0; i < this.editedParts.length; i++){
             if (this.editedParts[i].text === itemMain.text){
               for (let j = 0; j < this.editedParts[i].partsNested.length; j++){
                 if (this.editedParts[i].partsNested[j].text === pn.text){
                     this.editedParts[i].partsNested[j].leftOptions = JSON.parse(JSON.stringify(this.editedParts[i].partsNested[j].options));
                     this.editedParts[i].partsNested[j].selectedOptions = [];
                     this.editedParts[i].partsNested[j].selectedOption = null;
                     this.editedParts[i].partsNested[j].selectedOption = null;
                     this.editedParts[i].reverted = true;

                     break;
                   }
                 }
               }
           }
    }

    onOptionSelected(itemMain: PartEdited, event: Event) {
      const target = event.target as HTMLSelectElement;
      if (!this.editedParts){
        return;
      }
      const selectedOption = itemMain.options.find(option => option.text.includes(target.value.trim()));
      for (let i = 0; i < this.editedParts.length; i++) {
        if (this.editedParts[i].text === itemMain.text) {
          this.editedParts[i].selectedOption = JSON.parse(JSON.stringify(selectedOption));
        }

        const partsNested = this.editedParts[i].selectedOption?.partsNested;

        if (partsNested?.[0]?.bracketType === '>') {
          this.editedParts[i].reverted = false;
          break;
        }

        if (partsNested && partsNested.length > 1) {
          this.editedParts[i].reverted = false;
        }
      }
    }


  onXOptionSelected(itemMain: PartEdited, pn: PartEdited, event: Event, bracketType: string){

    const target = event.target as HTMLSelectElement;

    if (target.value.trim() === ''){
      return;
    }
    const selectedOption = pn.options.find(option => option.text.includes(target.value.trim()));

    if (!selectedOption) {
        console.error('Selected option not found or invalid.');
        return;
      }

    if (!this.editedParts){
      return;
    }

     for (const element of this.editedParts) {

       if (element.text.trim() === itemMain.text.trim()) {
         for (let j = 0; j < element.leftOptions.length; j++) {
           if (element.leftOptions[j].text.trim() === pn.text.trim()) {

             if (bracketType === 'multipleBracket' && selectedOption.partsNested && selectedOption.partsNested.length > 1) {
               // add item to selected options list
               element.selectedOptions.push(JSON.parse(JSON.stringify(element.leftOptions[j])));

               // remove item from left options list
               element.leftOptions.splice(j, 1);

               // shuffle array to randomize
               //this.shuffleArray(this.editedParts[i].leftOptions);

               element.reverted = false;

             } else if (bracketType === 'singleBracket') {
               // add item to selected options list
               element.selectedOption = JSON.parse(JSON.stringify(selectedOption));
               element.reverted = false;

                  }
             }
           }
         break;
         }
       }


    }

  logMessage(message: string): void {
    console.log(message);
  }

  onMultipleItemOptionSelected(itemMain: PartEdited, event: Event){
      const target = event.target as HTMLSelectElement;
      const selectedOption = itemMain.options.find(option => option.text.includes(target.value.trim()));

      if (target.value.trim() === ''){
        return;
      }

    if (!this.editedParts){
      return;
    }

      if (selectedOption) {
        for (const element of this.editedParts) {
          if (element.text === itemMain.text) {
            element.selectedOptions.push(JSON.parse(JSON.stringify(selectedOption)));
            element.leftOptions = element.leftOptions.filter(
              option => option.text !== selectedOption.text
            );
            //this.shuffleArray(this.editedParts[i].leftOptions);
            break;
          }
        }
      } else {
        console.error('Selected option not found in itemMain.options');
      }

    }

  onRevertMultipleButton(part: PartEdited){
    if (!this.editedParts){
      return;
    }
    for (const element of this.editedParts) {
      if (part.text === element.text) {
        element.reverted = true;
        element.selectedOptions = [];
        element.leftOptions = JSON.parse(JSON.stringify(element.options));
         break;
         }
       }

    }


   private shuffleArray(array: any[]) {
     for (let i = array.length - 1; i > 0; i--) {
       const j = Math.floor(Math.random() * (i + 1));
       [array[i], array[j]] = [array[j], array[i]];
     }
   }



  onMultipleItem3OptionSelected(part: PartEdited, pn: PartEdited, o2: PartEdited, event: Event){
    let value: string;
    value = (event.target as HTMLSelectElement).value;
    if (value === ''){
      return;
    }

    let selectedOption = o2.leftOptions.find(option => option.text.includes(value.trim()));

    if (!selectedOption) {
        return;
    }
    if (!this.editedParts){
      return;
    }

    for (let i = 0; i < this.editedParts.length; i++){
       if (this.editedParts[i].text === part.text){

         for (let j = 0; j < this.editedParts[i].partsNested.length; j++){
           if (this.editedParts[i].partsNested[j].text === pn.text){

             for (let f = 0; f < this.editedParts[i].partsNested[j].options.length; f++){
               if (pn.selectedOption && this.editedParts[i].partsNested[j].options[f].text === pn.selectedOption.text){

                    for (let z = 0; z < this.editedParts[i].partsNested[j].options[f].partsNested.length; z++){

                            if (this.editedParts[i].partsNested[j].options[f].partsNested[z].text === o2.text){
                                  for (let g = 0; g < this.editedParts[i].partsNested[j].options[f].partsNested[z].leftOptions.length; g++){
                                    if (this.editedParts[i].partsNested[j].options[f].partsNested[z].leftOptions[g].text === selectedOption.text){
                                          // remove item from left options list
                                          // add item to selected options list
                                          this.editedParts[i].partsNested[j].options[f].partsNested[z].selectedOptions.push(JSON.parse(JSON.stringify(selectedOption)));
                                          this.editedParts[i].partsNested[j].options[f].partsNested[z].leftOptions.splice(j, 1);

                                          // shuffle to make options randomized
                                          //this.shuffleArray(this.editedParts[i].partsNested[j].options[f].partsNested[z].leftOptions);

                                          this.editedParts[i].partsNested[j].options[f].partsNested[z].reverted = false;

                                      }
                                    }
                              }
                      }
                 }
               }
             }
           }

         }
       }

    }


    private checkPart(part: Part, isInnerPart: boolean, indexOuter: number) {
        let trimmedText = '';
      if (!this.editedParts){
        return;
      }
        if (part.bracketType === 'C') {
            if (part.text[0] === '(' || part.text[0] === '[' || part.text[0] === '{' || part.text[0] === '<') {
                part.text = part.text.slice(1);
            }
            if (
                part.text[part.text.length - 1] === ')' ||
                part.text[part.text.length - 1] === ']' ||
                part.text[part.text.length - 1] === '}' ||
                part.text[part.text.length - 1] === '>'
            ) {
                part.text = part.text.slice(0, part.text.length - 1);
            }
            let partEdited: PartEdited = {
                bracketType: part.bracketType,
                openingIndex: part.openingIndex,
                closingIndex: part.closingIndex,
                isOptional: part.optional,
                partsNested: [],
                options: [],
                leftOptions: [],
                selectedOptions: [],
                selectedOption: null,
                inputText: '',
                type: 'core',
                text: part.text,
                included: true,
                reverted: true,
            };
            if (isInnerPart === false) {
                this.editedParts.push(partEdited);
            }
            if (isInnerPart && indexOuter !== -1) {
                this.editedParts[indexOuter].partsNested.push(partEdited);
            }
        } else {
            trimmedText = part.text.slice(1, -1);

            // Check if there are options on the first level,
            // then check if it is nested if there are no options on the first level
            let isOptionsOuterLevel = this.checkIsOptionsOuterLevel(trimmedText, '|');
            let isNested = this.checkIsNested(trimmedText);


           // let isEnterText = this.checkIsEnterText(trimmedText);

            let typeTrimmedText = 'core';
            let opt: string[] = [];
            let optPartEdited: PartEdited[] = [];
//             if (isEnterText === true){
//               typeTrimmedText = 'enterText';
//
//             }
            if (isNested === true && isOptionsOuterLevel === false) {
                typeTrimmedText = 'nested';

            } else if (isOptionsOuterLevel === true) {
                typeTrimmedText = 'all_options';
                opt = this.getOptions(part, '', '|');

                // Change options to PartEdited type
                for (let i = 0; i < opt.length; i++) {
                    let partEditedForOption: PartEdited = {
                        bracketType: part.bracketType,
                        openingIndex: -1,
                        closingIndex: -1,
                        text: opt[i],
                        isOptional: false,
                        partsNested: [],
                        options: [],
                        leftOptions: [],
                        selectedOptions: [],
                        selectedOption: null,
                        inputText: '',
                        type: 'option',
                        included: true,
                        reverted: true,
                    };
                    optPartEdited.push(partEditedForOption);
                }
            }

            for (let i = 0; i < optPartEdited.length; i++) {
                let textTemp = optPartEdited[i].text;
                let indexBegin = -1;
                let indexEnd = -1;
                for (let j = 0; j < textTemp.length; j++) {
                    if (textTemp[j] === '(' || textTemp[j] === '{' || textTemp[j] === '[' || textTemp[j] === '<') {
                        indexBegin = j;
                        break;
                    }
                }
                for (let k = textTemp.length - 1; k >= 0; k--) {
                    if (textTemp[k] === ')' || textTemp[k] === '}' || textTemp[k] === ']' || textTemp[k] === '>') {
                        indexEnd = k;
                        break;
                    }
                }

                let subPartsExtracted: string[] = [];
                let subPartsEdited: PartEdited[] = [];
                if (textTemp.substring(0, indexBegin) !== '') {
                    subPartsExtracted.push(textTemp.substring(0, indexBegin));
                }

                if (textTemp.substring(indexBegin, indexEnd + 1) !== '') {
                    subPartsExtracted.push(textTemp.substring(indexBegin, indexEnd + 1));
                }

                if (textTemp.substring(indexEnd + 1, textTemp.length) !== '') {
                    subPartsExtracted.push(textTemp.substring(indexEnd + 1, textTemp.length));
                }

                let typeExtracted = 'core';
                let optExtracted: string[] = [];
                let optExtractedPartEdited: PartEdited[] = [];
                for (let h = 0; h < subPartsExtracted.length; h++) {
                    typeExtracted = 'core';
                    optExtracted = [];
                    optExtractedPartEdited = [];

                    if (this.checkIsNested(subPartsExtracted[h])) {
                        typeExtracted = 'nested';
                    }
                    if (this.checkIsOptionsOuterLevel(subPartsExtracted[h], ',')) {
                        optExtracted = this.getOptions(part, subPartsExtracted[h], ',');

                        // Change options to PartEdited type
                        for (let f = 0; f < optExtracted.length; f++) {
                            let partEditedForOptionExt2: PartEdited = {
                                bracketType: part.bracketType, // Carry bracketType
                                openingIndex: -1,
                                closingIndex: -1,
                                text: optExtracted[f],
                                isOptional: false,
                                partsNested: [],
                                options: [],
                                selectedOption: null,
                                inputText: '',
                                leftOptions: [],
                                selectedOptions: [],
                                type: 'option',
                                included: true,
                                reverted: true,
                            };
                            optExtractedPartEdited.push(partEditedForOptionExt2);
                        }

                        typeExtracted = 'all_options';
                    }

                    let partEditedForOption: PartEdited = {
                        bracketType: textTemp[textTemp.length - 1],
                        openingIndex: -1,
                        closingIndex: -1,
                        text: subPartsExtracted[h],
                        isOptional: false,
                        partsNested: [],
                        options: JSON.parse(JSON.stringify(optExtractedPartEdited)),
                        leftOptions: JSON.parse(JSON.stringify(optExtractedPartEdited)),
                        selectedOptions: [],
                        selectedOption: null,
                        inputText: '',
                        type: typeExtracted,
                        included: true,
                        reverted: true,
                    };
                    subPartsEdited.push(partEditedForOption);
                }
                optPartEdited[i].partsNested = subPartsEdited;
            }

            let partEdited: PartEdited = {
                bracketType: part.bracketType,
                openingIndex: part.openingIndex,
                closingIndex: part.closingIndex,
                isOptional: part.optional,
                partsNested: [],
                options: JSON.parse(JSON.stringify(optPartEdited)),
                leftOptions: JSON.parse(JSON.stringify(optPartEdited)),
                selectedOptions: [],
                selectedOption: null,
                inputText: '',
                type: typeTrimmedText,
                text: trimmedText,
                included: true,
                reverted: true,
            };

            if (isInnerPart === false) {
                this.editedParts.push(partEdited);
            }
            if (isInnerPart && indexOuter !== -1) {
                this.editedParts[indexOuter].partsNested.push(partEdited);
            }
        }
    }


    private checkIsEnterText(text: string){
      if (text[0] === '<' && text[text.length - 1] === '>'){
        return true;
        }
        return false;
      }


    checkIsNested(text: string){
      for (let i = 0; i < text.length; i++){
        const char = text[i];
        if (char === '{' || char === '(' || char === '[' || char === '<'){
          return true;
          }
        }
      return false;
      }


    parseText(text: string): string[] {
      // Remove the surrounding brackets [] if present
      if (text.startsWith("[") && text.endsWith("]")) {
        text = text.slice(1, -1);
      }

      // Split the text into normal parts and brackets using regex
      const regex = /<[^>]+>|[^<]+/g;
      return text.match(regex)?.map(part => part.trim()) || [];
    }


    isLetter(char: string): boolean {
      if (!char) return false;
      return /^[a-zA-Z]$/.test(char);
    }


    getOptions(part: Part | null, textFlat: string, c: string): string[]{

          let trimmedText = '';
          if (textFlat === '' && part !== null){
              trimmedText = part.text.slice(1, -1);
          } else {
            trimmedText = textFlat.slice(1, -1);
            }
          const options: string[] = [];
          let currentOption = '';
          let bracketLevel = 0;

          for (let i = 0; i < trimmedText.length; i++) {
              const char = trimmedText[i];

              if (char === '[' || char === '{' || char === '(' || char === '<') {
                  bracketLevel++;
              } else if (char === ']' || char === '}' || char === ')' || char === '>') {
                  bracketLevel--;
              }

              if (char === c && bracketLevel === 0) {
                  options.push(currentOption.trim());
                  currentOption = '';
              } else {
                  currentOption += char;
              }
          }

          if (currentOption) {
              options.push(currentOption.trim());
          }

          return options;
      }


    private checkIsOptionsOuterLevel(text: string, c: string): boolean{
        const trimmedText = text.slice(1, -1);
        const options: string[] = [];
        let bracketLevel = 0;

        for (let i = 0; i < trimmedText.length; i++) {
            const char = trimmedText[i];

            if (char === '[' || char === '{' || char === '(' || char === '<') {
                bracketLevel++;
            } else if (char === ']' || char === '}' || char === ')' || char === '>') {
                bracketLevel--;
            }

            if (char === c && bracketLevel === 0) {
                return true;
            }
        }

        return false;
      }

}
