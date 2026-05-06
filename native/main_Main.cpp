#include "main_Main.h"
#include <jni.h>
#include <cmath>
#include <iostream>
#include <vector>

const int BOARD_SIZE = 8;
int board[BOARD_SIZE][BOARD_SIZE] = {
        {2, 0, 2, 0, 2, 0, 2, 0},
        {0, 2, 0, 2, 0, 2, 0, 2},
        {2, 0, 2, 0, 2, 0, 2, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 1, 0, 1, 0, 1, 0, 1},
        {1, 0, 1, 0, 1, 0, 1, 0},
        {0, 1, 0, 1, 0, 1, 0, 1}
};



bool player1Turn = true;

extern "C" JNIEXPORT jboolean JNICALL Java_main_Main_isPlayer1Turn(JNIEnv *env, jobject obj) {
    return player1Turn ? JNI_TRUE : JNI_FALSE;
}

bool hasCaptureFrom(int player, int row, int col) {
    int piece = board[row][col];

    if (piece == 0)
        return false;

    int opponent = (player == 1) ? 2 : 1;
    int opponentKing = (player == 1) ? 4 : 3;

    int directions[4][2] = {
            {-1, -1},
            {-1, 1},
            {1, -1},
            {1, 1}
    };

    for (int i = 0; i < 4; ++i) {
        int dirRow = directions[i][0];
        int dirCol = directions[i][1];

        int curRow = row + dirRow;
        int curCol = col + dirCol;
        int endRow = row + 2 * dirRow;
        int endCol = col + 2 * dirCol;

        if (curRow >= 0 && curRow < BOARD_SIZE && curCol >= 0 && curCol < BOARD_SIZE &&
            endRow >= 0 && endRow < BOARD_SIZE && endCol >= 0 && endCol < BOARD_SIZE) {

            int midPiece = board[curRow][curCol];
            int endPiece = board[endRow][endCol];

            int midPiecePlayer = (midPiece == 1 || midPiece == 3) ? 1 : (midPiece == 2 || midPiece == 4) ? 2 : 0;

            if ((midPiecePlayer == (3 - player)) && endPiece == 0) {
                return true;
            }
        }
    }

    if (piece == 3 || piece == 4) {
        for (int i = 0; i < 4; ++i) {
            int dirRow = directions[i][0];
            int dirCol = directions[i][1];
            int curRow = row + dirRow;
            int curCol = col + dirCol;
            bool opponentEncountered = false;

            while (curRow >= 0 && curRow < BOARD_SIZE && curCol >= 0 && curCol < BOARD_SIZE) {
                int curPiece = board[curRow][curCol];
                if (curPiece == 0) {
                    if (opponentEncountered)
                        return true;
                } else {
                    int curPiecePlayer = (curPiece == 1 || curPiece == 3) ? 1 : 2;
                    if (curPiecePlayer == player) {
                        break;
                    } else {
                        if (opponentEncountered)
                            break;
                        opponentEncountered = true;
                    }
                }
                curRow += dirRow;
                curCol += dirCol;
            }
        }
    }

    return false;
}




bool hasCaptureMoves(int player) {
    for (int row = 0; row < BOARD_SIZE; ++row) {
        for (int col = 0; col < BOARD_SIZE; ++col) {
            int piece = board[row][col];
            int piecePlayer;
            if (piece == 1 || piece == 3)
                piecePlayer = 1;
            else if (piece == 2 || piece == 4)
                piecePlayer = 2;
            else
                continue;

            if (piecePlayer == player) {
                if (hasCaptureFrom(player, row, col))
                    return true;
            }
        }
    }
    return false;
}



bool isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
    if (fromRow < 0 || fromRow >= BOARD_SIZE || fromCol < 0 || fromCol >= BOARD_SIZE ||
        toRow < 0 || toRow >= BOARD_SIZE || toCol < 0 || toCol >= BOARD_SIZE)
        return false;

    int piece = board[fromRow][fromCol];
    int target = board[toRow][toCol];

    if (piece == 0 || target != 0)
        return false;

    int player = (piece == 1 || piece == 3) ? 1 : 2;
    int opponent = (player == 1) ? 2 : 1;
    int opponentKing = (player == 1) ? 4 : 3;

    int rowDiff = toRow - fromRow;
    int colDiff = toCol - fromCol;

    if (abs(rowDiff) != abs(colDiff))
        return false;

    if (piece == 1 || piece == 2) {
        if (hasCaptureMoves(player)) {
            if (abs(rowDiff) != 2)
                return false;

            int midRow = (fromRow + toRow) / 2;
            int midCol = (fromCol + toCol) / 2;
            int midPiece = board[midRow][midCol];

            if (midPiece == opponent || midPiece == opponentKing)
                return true;
            else
                return false;
        } else {
            if (abs(rowDiff) == 1) {
                int forwardDir = (player == 1) ? -1 : 1;
                if (rowDiff != forwardDir)
                    return false;

                return true;
            } else {
                return false;
            }
        }
    }
    else if (piece == 3 || piece == 4) {
        int dirRow = (rowDiff > 0) ? 1 : -1;
        int dirCol = (colDiff > 0) ? 1 : -1;

        int curRow = fromRow + dirRow;
        int curCol = fromCol + dirCol;
        bool opponentEncountered = false;

        while (curRow != toRow && curCol != toCol) {
            int curPiece = board[curRow][curCol];
            if (curPiece != 0) {
                int curPiecePlayer = (curPiece == 1 || curPiece == 3) ? 1 : 2;
                if (curPiecePlayer == player)
                    return false;
                else {
                    if (opponentEncountered)
                        return false;
                    opponentEncountered = true;
                }
            }
            curRow += dirRow;
            curCol += dirCol;
        }

        if (opponentEncountered) {
            return true;
        } else {
            if (hasCaptureMoves(player))
                return false;

            return true;
        }
    }

    return false;
}




extern "C" JNIEXPORT jobjectArray JNICALL Java_main_Main_getPossibleMoves(JNIEnv *env, jobject obj, jint row, jint col) {
    std::vector<std::pair<int, int>> moves;

    int piece = board[row][col];
    if (piece == 0)
        return env->NewObjectArray(0, env->FindClass("[I"), nullptr);

    int player = (piece == 1 || piece == 3) ? 1 : 2;
    bool mustCapture = hasCaptureMoves(player);

    int directions[4][2] = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    if (piece == 1 || piece == 2) {
        int forwardDir = (player == 1) ? -1 : 1;

        for (int i = 0; i < 4; ++i) {
            int dirRow = directions[i][0];
            int dirCol = directions[i][1];

            if (mustCapture) {
                int midRow = row + dirRow;
                int midCol = col + dirCol;
                int endRow = row + 2 * dirRow;
                int endCol = col + 2 * dirCol;

                if (endRow >= 0 && endRow < BOARD_SIZE && endCol >= 0 && endCol < BOARD_SIZE) {
                    int midPiece = board[midRow][midCol];
                    int endPiece = board[endRow][endCol];

                    if ((midPiece == (player == 1 ? 2 : 1) || midPiece == (player == 1 ? 4 : 3)) && endPiece == 0) {
                        moves.push_back({endRow, endCol});
                    }
                }
            } else {
                if (dirRow == forwardDir) {
                    int newRow = row + dirRow;
                    int newCol = col + dirCol;
                    if (newRow >= 0 && newRow < BOARD_SIZE && newCol >= 0 && newCol < BOARD_SIZE && board[newRow][newCol] == 0) {
                        moves.push_back({newRow, newCol});
                    }
                }
            }
        }
    }
    else if (piece == 3 || piece == 4) {
        for (int i = 0; i < 4; ++i) {
            int dirRow = directions[i][0];
            int dirCol = directions[i][1];
            int curRow = row + dirRow;
            int curCol = col + dirCol;
            bool opponentEncountered = false;

            while (curRow >= 0 && curRow < BOARD_SIZE && curCol >= 0 && curCol < BOARD_SIZE) {
                int curPiece = board[curRow][curCol];

                if (curPiece == 0) {
                    if (mustCapture) {
                        if (opponentEncountered) {
                            moves.push_back({curRow, curCol});
                        }
                    } else {
                        if (!opponentEncountered) {
                            moves.push_back({curRow, curCol});
                        }
                    }
                } else {
                    int curPiecePlayer = (curPiece == 1 || curPiece == 3) ? 1 : 2;
                    if (curPiecePlayer == player) {
                        break;
                    } else {
                        if (opponentEncountered) {
                            break;
                        }
                        opponentEncountered = true;
                    }
                }

                curRow += dirRow;
                curCol += dirCol;
            }
        }
    }

    jclass intArrayClass = env->FindClass("[I");
    jobjectArray result = env->NewObjectArray(moves.size(), intArrayClass, nullptr);

    for (size_t i = 0; i < moves.size(); ++i) {
        jintArray moveArray = env->NewIntArray(2);
        jint temp[2] = {moves[i].first, moves[i].second};
        env->SetIntArrayRegion(moveArray, 0, 2, temp);
        env->SetObjectArrayElement(result, i, moveArray);
        env->DeleteLocalRef(moveArray);
    }

    return result;
}



extern "C" JNIEXPORT jboolean JNICALL Java_main_Main_movePiece(JNIEnv *env, jobject obj, jint fromRow, jint fromCol, jint toRow, jint toCol) {
    int piece = board[fromRow][fromCol];
    int player = (piece == 1 || piece == 3) ? 1 : 2;

    if ((player1Turn && player != 1) || (!player1Turn && player != 2)) {
        return JNI_FALSE;
    }

    if (isValidMove(fromRow, fromCol, toRow, toCol)) {
        board[toRow][toCol] = board[fromRow][fromCol];
        board[fromRow][fromCol] = 0;

        bool wasCapture = false;

        if (abs(toRow - fromRow) > 1) {
            wasCapture = true;
            int dirRow = (toRow - fromRow) / abs(toRow - fromRow);
            int dirCol = (toCol - fromCol) / abs(toCol - fromCol);
            int curRow = fromRow + dirRow;
            int curCol = fromCol + dirCol;

            while (curRow != toRow && curCol != toCol) {
                if (board[curRow][curCol] != 0) {
                    board[curRow][curCol] = 0;
                    break;
                }
                curRow += dirRow;
                curCol += dirCol;
            }
        }

        if ((player == 1 && toRow == 0 && piece != 3) || (player == 2 && toRow == BOARD_SIZE - 1 && piece != 4)) {
            board[toRow][toCol] = (player == 1) ? 3 : 4;
        }

        if (wasCapture && hasCaptureFrom(player, toRow, toCol)) {
            return JNI_TRUE;
        } else {
            player1Turn = !player1Turn;
            return JNI_TRUE;
        }
    } else {
        return JNI_FALSE;
    }
}





extern "C" JNIEXPORT jobjectArray JNICALL Java_main_Main_getBoardState(JNIEnv *env, jobject obj) {
    jclass intArrayClass = env->FindClass("[I");
    jobjectArray outer = env->NewObjectArray(BOARD_SIZE, intArrayClass, nullptr);

    for (int i = 0; i < BOARD_SIZE; i++) {
        jintArray inner = env->NewIntArray(BOARD_SIZE);
        jint temp[BOARD_SIZE];
        for (int j = 0; j < BOARD_SIZE; j++) {
            temp[j] = board[i][j];
        }
        env->SetIntArrayRegion(inner, 0, BOARD_SIZE, temp);
        env->SetObjectArrayElement(outer, i, inner);
        env->DeleteLocalRef(inner);
    }

    return outer;
}


extern "C" JNIEXPORT void JNICALL Java_main_Main_setBoardState(JNIEnv *env, jobject obj, jobjectArray newBoardState) {
    for (int i = 0; i < BOARD_SIZE; ++i) {
        jintArray row = (jintArray)env->GetObjectArrayElement(newBoardState, i);
        jint *rowElements = env->GetIntArrayElements(row, 0);
        for (int j = 0; j < BOARD_SIZE; ++j) {
            board[i][j] = rowElements[j];
        }
        env->ReleaseIntArrayElements(row, rowElements, 0);
        env->DeleteLocalRef(row);
    }
}

