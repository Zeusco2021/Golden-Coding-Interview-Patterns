package org.golden;

import java.util.HashSet;

public class SudokuValidator {

    public static boolean isValidSudoku(char[][] board) {
        // PASO 1: Creamos nuestros conjuntos para llevar registro
        // Un conjunto para FILAS (9 filas)
        // Un conjunto para COLUMNAS (9 columnas)
        // Un conjunto para CUADROS (9 cuadros)

        // Usamos arrays de HashSet para tener un conjunto por cada fila/columna/cuadro
        HashSet<Character>[] rows = new HashSet[9];
        HashSet<Character>[] cols = new HashSet[9];
        HashSet<Character>[] boxes = new HashSet[9];

        // Inicializamos cada conjunto
        for (int i = 0; i < 9; i++) {
            rows[i] = new HashSet<>();
            cols[i] = new HashSet<>();
            boxes[i] = new HashSet<>();
        }

        System.out.println("=== VERIFICANDO SUDOKU ===\n");

        // PASO 2: Recorremos cada celda del tablero
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                char current = board[i][j];

                // Si la celda está vacía ('.'), la ignoramos
                if (current == '.') {
                    continue;
                }

                // PASO 3: Calculamos a qué cuadro 3×3 pertenece esta celda
                // Fórmula mágica: (fila/3)*3 + (columna/3)
                int boxIndex = (i / 3) * 3 + (j / 3);

                System.out.println("Celda [" + i + "][" + j + "] = " + current);
                System.out.println("  Pertenece a:");
                System.out.println("    - Fila " + i);
                System.out.println("    - Columna " + j);
                System.out.println("    - Cuadro " + boxIndex);

                // PASO 4: Verificamos si el número YA EXISTE en: ¿Ya está en esta fila?
                if (rows[i].contains(current)) {
                    System.out.println("  ❌ ¡INVÁLIDO! El " + current +
                            " ya está en la fila " + i);
                    return false;
                }

                // ¿Ya está en esta columna?
                if (cols[j].contains(current)) {
                    System.out.println("  ❌ ¡INVÁLIDO! El " + current +
                            " ya está en la columna " + j);
                    return false;
                }

                // ¿Ya está en este cuadro?
                if (boxes[boxIndex].contains(current)) {
                    System.out.println("  ❌ ¡INVÁLIDO! El " + current +
                            " ya está en el cuadro " + boxIndex);
                    return false;
                }

                // PASO 5: Si no está repetido, lo agregamos a todos los conjuntos
                rows[i].add(current);
                cols[j].add(current);
                boxes[boxIndex].add(current);

                System.out.println("  ✅ Válido - Agregado a registros");
                System.out.println("  Fila " + i + " ahora tiene: " + rows[i]);
                System.out.println("  Columna " + j + " ahora tiene: " + cols[j]);
                System.out.println("  Cuadro " + boxIndex + " ahora tiene: " + boxes[boxIndex]);
                System.out.println();
            }
        }

        System.out.println("🎉 ¡Sudoku VÁLIDO! No hay números repetidos.");
        return true;
    }

    public static void main(String[] args) {
        char[][] board = {
                {'5','3','.','.','7','.','.','.','.'},
                {'6','.','.','1','9','5','.','.','.'},
                {'.','9','8','.','.','.','.','6','.'},
                {'8','.','.','.','6','.','.','.','3'},
                {'4','.','.','8','.','3','.','.','1'},
                {'7','.','.','.','2','.','.','.','6'},
                {'.','6','.','.','.','.','2','8','.'},
                {'.','.','.','4','1','9','.','.','5'},
                {'.','.','.','.','8','.','.','7','9'}
        };

        //boolean result = isValidSudoku(board);
        //System.out.println("\n¿Es válido? " + result);

        // Probemos con un tablero inválido
        System.out.println("\n" + "=".repeat(50));
        System.out.println("Probando tablero INVÁLIDO:\n");

        char[][] invalidBoard = {
                //{'5','3','.','.','7','.','.','.','.'},
                {'5','.','.','5','7','.','.','.','.'},
                {'6','5','.','1','9','5','.','.','.'}, // Dos 5's en fila 1
                {'.','9','8','.','.','.','.','6','.'},
                {'8','.','.','.','6','.','.','.','3'},
                {'4','.','.','8','.','3','.','.','1'},
                {'7','.','.','.','2','.','.','.','6'},
                {'.','6','.','.','.','.','2','8','.'},
                {'.','.','.','4','1','9','.','.','5'},
                {'.','.','.','.','8','.','.','7','9'}
        };

        isValidSudoku(invalidBoard);
    }
}