package com.chessvision.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final char[][] board = {
        {'r','n','b','q','k','b','n','r'}, {'p','p','p','p','p','p','p','p'},
        {'.','.','.','.','.','.','.','.'}, {'.','.','.','.','.','.','.','.'},
        {'.','.','.','.','.','.','.','.'}, {'.','.','.','.','.','.','.','.'},
        {'P','P','P','P','P','P','P','P'}, {'R','N','B','Q','K','B','N','R'}
    };
    private final Button[][] cells = new Button[8][8];
    private int sr=-1, sc=-1;
    private boolean white=true;
    private TextView status, fen;
    private final String pieces="KQRBNPkqrbnp";
    private final String glyphs="♔♕♖♗♘♙♚♛♜♝♞♟";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(25,29,35));
        getWindow().setNavigationBarColor(Color.rgb(25,29,35));
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(10,12,10,8); root.setBackgroundColor(Color.rgb(25,29,35));
        TextView title=new TextView(this); title.setText("CHESSVISION"); title.setTextColor(Color.WHITE); title.setTextSize(23); title.setGravity(Gravity.CENTER); root.addView(title,new LinearLayout.LayoutParams(-1,55));
        status=new TextView(this); status.setTextColor(Color.LTGRAY); status.setGravity(Gravity.CENTER); status.setText("White to move · select a piece"); root.addView(status,new LinearLayout.LayoutParams(-1,42));
        LinearLayout grid=new LinearLayout(this); grid.setOrientation(1); root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        for(int r=0;r<8;r++){ LinearLayout row=new LinearLayout(this); grid.addView(row,new LinearLayout.LayoutParams(-1,0,1)); for(int c=0;c<8;c++){ final int rr=r,cc=c; Button x=new Button(this); x.setPadding(0,0,0,0); x.setTextSize(25); x.setMinWidth(0); x.setMinimumWidth(0); x.setMinHeight(0); x.setAllCaps(false); cells[r][c]=x; x.setOnClickListener(v->tap(rr,cc)); row.addView(x,new LinearLayout.LayoutParams(0,-1,1)); } }
        fen=new TextView(this); fen.setTextColor(Color.LTGRAY); fen.setTextSize(10); fen.setTextIsSelectable(true); fen.setPadding(4,12,4,8); root.addView(fen);
        Button reset=new Button(this); reset.setText("Reset board"); reset.setOnClickListener(v->reset()); root.addView(reset,new LinearLayout.LayoutParams(-1,48));
        TextView note=new TextView(this); note.setTextColor(Color.GRAY); note.setTextSize(10); note.setGravity(Gravity.CENTER); note.setText("Prototype: board editor + FEN export. Engine and screen recognition are not included yet."); root.addView(note,new LinearLayout.LayoutParams(-1,42));
        setContentView(root); render();
    }
    private void tap(int r,int c){
        if(sr<0){ if(board[r][c]=='.')return; if(Character.isUpperCase(board[r][c])!=white)return; sr=r;sc=c; }
        else if(sr==r&&sc==c){sr=-1;sc=-1;}
        else {board[r][c]=board[sr][sc];board[sr][sc]='.';sr=-1;sc=-1;white=!white;}
        render();
    }
    private void reset(){
        char[][] a={{'r','n','b','q','k','b','n','r'},{'p','p','p','p','p','p','p','p'},{'.','.','.','.','.','.','.','.'},{'.','.','.','.','.','.','.','.'},{'.','.','.','.','.','.','.','.'},{'.','.','.','.','.','.','.','.'},{'P','P','P','P','P','P','P','P'},{'R','N','B','Q','K','B','N','R'}};
        for(int r=0;r<8;r++)System.arraycopy(a[r],0,board[r],0,8);white=true;sr=-1;render();
    }
    private void render(){
        for(int r=0;r<8;r++)for(int c=0;c<8;c++){
            char p=board[r][c];int i=pieces.indexOf(p);cells[r][c].setText(i<0?"":glyphs.substring(i,i+1));
            int color=(r==sr&&c==sc)?Color.rgb(224,190,85):(((r+c)%2==0)?Color.rgb(238,238,210):Color.rgb(118,150,86));
            cells[r][c].setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
            cells[r][c].setTextColor(Character.isUpperCase(p)?Color.WHITE:Color.rgb(25,25,25));
        }
        status.setText((white?"White":"Black")+" to move · tap a piece, then destination");
        fen.setText("FEN: "+toFen());
    }
    private String toFen(){
        StringBuilder s=new StringBuilder();
        for(int r=0;r<8;r++){int empty=0;for(int c=0;c<8;c++){char p=board[r][c];if(p=='.')empty++;else{if(empty>0){s.append(empty);empty=0;}s.append(p);}}if(empty>0)s.append(empty);if(r<7)s.append('/');}
        return s.append(white?" w - - 0 1":" b - - 0 1").toString();
    }
}