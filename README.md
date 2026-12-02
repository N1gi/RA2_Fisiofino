# Fisiofino

Video: https://drive.google.com/file/d/12C5fBUOoo9essAAn40zpcfpHqo2Xfdrt/view?usp=sharing 

## Proposta de millora del model relacional
Ara mateix, si un diagnòstic té més d’un medicament, es guarden tots junts en el camp treatment. La meva proposta és crear una taula Treatment amb una fila per a cada medicament. Cada fila guardaria el diagnòstic al qual pertany, el nom del medicament, la dosi i la freqüència.

Per exemple, si un pacient té un diagnòstic d’asma amb budesonida i salbutamol, es guardarien dues files relacionades amb el mateix diagnòstic. Així es podrien mostrar els medicaments per separat i canviar la dosi d’un sense tocar l’altre.