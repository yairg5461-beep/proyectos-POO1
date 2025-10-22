/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reproductor;

/**
 *
 * @author brand
 */
public class SongInfo {
    public String audioPath;
    public String title;
    public String imagePath;

    // El constructor para crear una nueva SongInfo
    public SongInfo(String audioPath, String title, String imagePath) {
        this.audioPath = audioPath;
        this.title = title;
        this.imagePath = imagePath;
    }
}
