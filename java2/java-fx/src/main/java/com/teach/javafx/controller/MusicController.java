package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import java.io.File;



public class MusicController {
    Media sound = new Media(MainApplication.class.getResource("music1.mp3").toString());
    // 创建MediaPlayer对象并播放音频
    MediaPlayer mediaPlayer = new MediaPlayer(sound);
    public void start(){
            mediaPlayer.play();
    }

    public void pause(){
        mediaPlayer.pause();
    }

}
