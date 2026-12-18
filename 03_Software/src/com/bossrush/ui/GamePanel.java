package com.bossrush.ui;

import com.bossrush.core.GameConfig;
import com.bossrush.core.InputState;
import com.bossrush.dto.PlayerProfileDTO;
import com.bossrush.dto.PlayerProfileMapper;
import com.bossrush.events.EventLog;
import com.bossrush.game.World;
import com.bossrush.persistence.ProfileRepository;
import com.bossrush.render.Renderer;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Panel Swing: captura el teclado, ejecuta el bucle a 60 Hz y escala el lienzo interno. */
@SuppressWarnings({"serial", "this-escape"})
public class GamePanel extends JPanel {
    private final World world;
    private final Renderer renderer = new Renderer();
    private final EventLog log = new EventLog();
    private final ProfileRepository repository;
    private final InputState input = new InputState();
    private final BufferedImage frame = new BufferedImage(GameConfig.WIDTH, GameConfig.HEIGHT, BufferedImage.TYPE_INT_ARGB);
    private String lastName = "";
    private PlayerProfileDTO profile;

    public GamePanel(World world, ProfileRepository repository) {
        this.world = world;
        this.repository = repository;
        world.events.subscribe(log);
        setPreferredSize(new Dimension(GameConfig.WIDTH * GameConfig.SCALE, GameConfig.HEIGHT * GameConfig.SCALE));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handle(e, true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                handle(e, false);
            }

            @Override
            public void keyTyped(KeyEvent e) {
                if (e.getKeyChar() >= 32 && e.getKeyChar() != 127) {
                    world.typeChar(e.getKeyChar());
                }
            }
        });
        new Timer(1000 / 60, ev -> tick()).start();
    }

    private void handle(KeyEvent e, boolean down) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> input.left = down;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> input.right = down;
            case KeyEvent.VK_UP, KeyEvent.VK_W -> input.up = down;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> input.down = down;
            case KeyEvent.VK_J, KeyEvent.VK_Z -> input.attackPressed |= down;
            case KeyEvent.VK_K, KeyEvent.VK_X, KeyEvent.VK_SPACE -> input.dashPressed |= down;
            case KeyEvent.VK_ENTER -> input.startPressed |= down;
            case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> input.pausePressed |= down;
            case KeyEvent.VK_BACK_SPACE -> {
                if (down) {
                    world.backspace();
                }
            }
            default -> { }
        }
    }

    private void tick() {
        world.update(GameConfig.STEP, input);
        String name = world.nameBuffer;
        if (world.state == World.State.MENU && !name.equals(lastName)) {
            lastName = name;
            profile = repository.find(name).map(PlayerProfileMapper::toDto).orElse(null);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.render(world, profile, log, frame);
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(frame, 0, 0, getWidth(), getHeight(), null);
    }
}
