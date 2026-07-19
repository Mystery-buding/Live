package mystery_buding.live.client;

import mystery_buding.live.client.cosmic.GeometryLoaderCosmic;
import mystery_buding.live.render.CosmicShaders;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class CosmicClient {

    private static boolean menuShown = false;
    private static int lightLevel = 999;
    private static JFrame lightFrame = null;

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CosmicClient::onClientSetup);
        modEventBus.addListener(CosmicClient::onRegisterGeometryLoaders);
        modEventBus.addListener(CosmicClient::onRegisterShaders);
        modEventBus.addListener(CosmicClient::onTextureAtlasStitched);

        MinecraftForge.EVENT_BUS.addListener(CosmicClient::onScreenRenderPre);
        MinecraftForge.EVENT_BUS.addListener(CosmicClient::onScreenRenderPost);
        MinecraftForge.EVENT_BUS.addListener(CosmicClient::onClientTick);
    }

    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("cosmic", new GeometryLoaderCosmic());
    }

    public static void onRegisterShaders(RegisterShadersEvent event) {
        CosmicShaders.onRegisterShaders(event);
    }

    public static void onTextureAtlasStitched(TextureStitchEvent event) {
        CosmicShaders.onTextureAtlasStitched(event);
    }

    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        CosmicShaders.cosmicInventoryRender = true;
    }

    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        CosmicShaders.cosmicInventoryRender = false;
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            loadLightLevel();
        });
    }

    public static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null && !menuShown) {
            menuShown = true;
            showLightMenu();
        }
    }

    private static void loadLightLevel() {
        File file = new File(Minecraft.getInstance().gameDirectory, "light_level.txt");
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line = reader.readLine();
                if (line != null && !line.isEmpty()) {
                    lightLevel = Integer.parseInt(line.trim());
                }
            } catch (Exception e) {
                lightLevel = 999;
            }
        }
    }

    private static void saveLightLevel(int level) {
        lightLevel = level;
        File file = new File(Minecraft.getInstance().gameDirectory, "light_level.txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(String.valueOf(level));
        } catch (Exception e) {
        }
    }

    private static void showLightMenu() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                if (lightFrame == null) {
                    lightFrame = new JFrame("虚空之剑光照设置");
                    lightFrame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
                    lightFrame.setSize(460, 220);
                    lightFrame.setLocationRelativeTo(null);
                    lightFrame.setAlwaysOnTop(true);
                    lightFrame.setResizable(false);

                    JPanel panel = new JPanel(new BorderLayout(10, 10));
                    panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

                    JLabel title = new JLabel("虚空之剑光照亮度", SwingConstants.CENTER);
                    title.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
                    panel.add(title, BorderLayout.NORTH);

                    JPanel center = new JPanel(new BorderLayout(5, 5));
                    JLabel valueLabel = new JLabel("当前亮度: " + lightLevel + " / 999", SwingConstants.CENTER);
                    valueLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
                    center.add(valueLabel, BorderLayout.NORTH);

                    JSlider slider = new JSlider(JSlider.HORIZONTAL, 0, 999, lightLevel);
                    slider.setMajorTickSpacing(100);
                    slider.setMinorTickSpacing(10);
                    slider.setPaintTicks(true);
                    slider.setPaintLabels(true);
                    slider.addChangeListener(e -> {
                        int val = slider.getValue();
                        valueLabel.setText("当前亮度: " + val + " / 999");
                        saveLightLevel(val);
                    });
                    center.add(slider, BorderLayout.CENTER);
                    panel.add(center, BorderLayout.CENTER);

                    JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
                    JButton apply = new JButton("应用");
                    apply.addActionListener(e -> {
                        int val = slider.getValue();
                        saveLightLevel(val);
                        apply.setText("已应用");
                        Timer t = new Timer(1200, ev -> apply.setText("应用"));
                        t.setRepeats(false);
                        t.start();
                    });
                    JButton close = new JButton("关闭");
                    close.addActionListener(e -> lightFrame.setVisible(false));
                    bottom.add(apply);
                    bottom.add(close);
                    panel.add(bottom, BorderLayout.SOUTH);

                    lightFrame.setContentPane(panel);
                }
                lightFrame.setVisible(true);
                lightFrame.toFront();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
