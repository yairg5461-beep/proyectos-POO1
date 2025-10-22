/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package reproductor;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.JOptionPane;
import java.util.List;
import java.util.ArrayList;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.Timer;
import javax.swing.ImageIcon; // Importante para la carátula
import java.awt.Image;
/**
 *
 * @author brand
 */
public class reproductorhome extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(reproductorhome.class.getName());
    
    
    private Clip clip;
    private long clipPosition = 0;
    private Timer timer;
    
    private List<SongInfo> playlist = new ArrayList<>();
    private int currentSongIntex = 0;
    
    
    
    

    /**
     * Creates new form reproductorhome
     */
    public reproductorhome() {
        playlist.add(new SongInfo(
        "C:\\Users\\Heber\\Downloads\\TOOL_-_Sober__Official_Video__MP3_320K__1_.wav",
        "TOOL_-_Sober",
        "C:\\Users\\Heber\\Downloads\\sober.jpeg"
        ));
        playlist.add(new SongInfo(
        "C:\\Users\\Heber\\Downloads\\TOOL_-_Schism__Official_Video__MP3_320K__1_.wav",
        "TOOL_-_Schism",
        "C:\\Users\\Heber\\Downloads\\Schism.jpeg"
        ));
        playlist.add(new SongInfo(
        "C:\\Users\\Heber\\Downloads\\Gojira_-_Silvera_[OFFICIAL_VIDEO](MP3_320K)[1].wav",
        "Gojira_-_Silvera",
        "C:\\Users\\Heber\\Downloads\\stranded.jpeg"
        ));
        playlist.add(new SongInfo(
        "C:\\Users\\Heber\\Downloads\\Gojira_-_Stranded_[OFFICIAL_VIDEO](MP3_320K)[1].wav",
        "Gojira_-_Stranded",
        "C:\\Users\\Heber\\Downloads\\stranded.jpeg"
        ));
        playlist.add(new SongInfo(
        "C:\\Users\\Heber\\Downloads\\Gojira_-_Mea_Culpa_(Ah__Ça_ira_)_[OFFICIAL_VIDEO](MP3_320K)[1].wav",
        "Gojira_-_Mea_Culpa",
        "C:\\Users\\Heber\\Downloads\\mea culpa.jpeg"
        ));
        initComponents();
    }

    private void loadVisuals(SongInfo currentSong) {
        // Asumiendo jLabel3 = Carátula, jLabel4 = Título
        
        // 1. Mostrar Título (jLabel4)
        if (jLabel4 != null) {
            jLabel4.setText(currentSong.title); 
        }

        // 2. Cargar Carátula (jLabel3)
        if (jLabel3 != null) {
            try {
                // Comprobación de existencia de archivo
                File imageFile = new File(currentSong.imagePath);
                if (!imageFile.exists()){
                     jLabel3.setIcon(null); // Limpiar si no se encuentra
                     return;
                }
                
                ImageIcon icon = new ImageIcon(currentSong.imagePath);

                // Escalar la imagen al tamaño de la etiqueta
                Image img = icon.getImage();
                Image scaledImg = img.getScaledInstance(
                    jLabel3.getWidth(), jLabel3.getHeight(), Image.SCALE_SMOOTH); 

                jLabel3.setIcon(new ImageIcon(scaledImg));

            } catch (Exception e) {
                jLabel3.setIcon(null); 
                System.err.println("Error al cargar imagen: " + e.getMessage());
            }
        }
    }
    
    private String formatTime(long millis){
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        
        return String.format("%02d:%02d", minutes,seconds);
    }
    public void cargarYReproducir(){
        
        SongInfo currentSong = playlist.get(currentSongIntex); 
        String filepath = currentSong.audioPath;
        
        
        
    
        if (clip != null && clip.isOpen() && clipPosition > 0){
            
           clip.setMicrosecondPosition(clipPosition);
           clip.start();
           startTimer();
           
          loadVisuals(currentSong); // Carga la imagen al reanudar
          return;
    
            
        }
        if (clip != null && clip.isRunning()){
            clip.stop();
            stopTimer();
            clip.close();
            clipPosition = 0;
        }
        try{
            File audioFile = new File(filepath);
            if (!audioFile.exists()){
                JOptionPane.showMessageDialog(this,"error: archivo no encontrado","error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            loadVisuals(currentSong);
            
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            
            clip.setMicrosecondPosition(0);
            clipPosition = 0;
            clip.start();
            startTimer();
            System.out.println("reproduciendo: " + filepath);
            
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,"Error al reproducir: " + e.getMessage(),"error de audio", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            
        }
    }
    public void pausar(){
        clipPosition = clip.getMicrosecondPosition();
        stopTimer();
        clip.stop();
    }
    public void detener(){
        if (clip != null && clip.isRunning()){
            clip.stop();
            stopTimer();
            clip.setMicrosecondPosition(0);
            
            clipPosition = 0;
            
            System.out.println("reproduccion detenida y reinciado al incio");    
        }
        clipPosition = 0;
    }
    public void nextSong(){
        if (clip != null && clip.isRunning()){
            clip.stop();
            stopTimer();
            clip.close();
            clipPosition = 0;
        }
        currentSongIntex++;
        
        if (currentSongIntex >= playlist.size()){
            currentSongIntex = 0;
        }
        
       
        cargarYReproducir();
    }
    public void previousSong(){
        if (clip != null && clip.isRunning()){
            clip.stop();
            stopTimer();
            clip.close();
            clipPosition = 0;
        }
        currentSongIntex--;
        
        if (currentSongIntex < 0){
            currentSongIntex = playlist.size() -1;
        }
        
     
        
        cargarYReproducir();
    }
        public void stopTimer(){
            if (timer != null){
                timer.stop();
            }
        }
        public void startTimer(){
            if(clip == null)return;
            
            int songLength = (int) (clip.getMicrosecondLength()/ 1000);
            
            jSlider1.setMaximum(songLength);
            jSlider1.setMinimum(0);
            jSlider1.setValue(0);
            
            if (jLabel2 != null){
                jLabel2.setText(formatTime(songLength));
            }
            
            ActionListener listener = new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    if(clip != null && clip.isRunning()){
                    
                    int currentPos = (int) (clip.getMicrosecondPosition() / 1000);
                    
                    jSlider1.setValue(currentPos);
                    
                    if (jLabel1 != null){
                        jLabel1.setText(formatTime(currentPos));
                    }
                    
                    int totalLength =  jSlider1.getMaximum();
                    int timeLeft = totalLength - currentPos;
                    if(jLabel2 != null){
                        jLabel2.setText("-" + formatTime(timeLeft));
                    }
                    
                    if (currentPos >= jSlider1.getMaximum() - 100){
                        stopTimer();
                    }
                } else {
                        stopTimer();
                }
            }
            
          
        };
        stopTimer();
        timer = new Timer(100, listener);
        timer.start();
}
            
        
   
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jSlider1 = new javax.swing.JSlider();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jButton1.setText("▶");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("⏸");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("⏹");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("⏭");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setText("⏮");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jSlider1.setMaximum(1000);

        jLabel1.setText("00:00");

        jLabel2.setText("00:00");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSlider1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(35, 35, 35))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(108, 108, 108)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jSlider1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4)
                    .addComponent(jButton5))
                .addGap(69, 69, 69))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 380, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 374, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 260, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
       
        cargarYReproducir();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        pausar();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        detener();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        nextSong();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        previousSong();
    }//GEN-LAST:event_jButton5ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new reproductorhome().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JSlider jSlider1;
    // End of variables declaration//GEN-END:variables
}
