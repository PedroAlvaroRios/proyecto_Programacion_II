package proyecto_de_algebra.vista;

import proyecto_de_algebra.modelo.Estacion;
import proyecto_de_algebra.modelo.MapaAula;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Motor Raycaster 2.5D estilo DOOM para el aula del Escape Room.
 * Dibuja paredes, piso, techo, mobiliario y los objetos interactivos con Z-Buffer.
 */
public class Renderizador3D {

    private static final int RENDER_W = 450;
    private static final int RENDER_H = 320;
    private static final int TEX_SIZE = 64;

    private static final int TEX_FLOOR = 5;
    private static final int TEX_CEILING = 6;
    private static final int SPR_SALIDA_ABIERTA = 25;
    private static final int SPR_RESUELTO = 26;

    private static class ItemRender {
        double x, y, distSq;
        int texturaId;
        double anchoEscala, altoEscala;
        int tipoAncla; // 0=piso, 1=mesa, 2=pared/alto, 3=suelo bajo, 4=techo/pared alta
        double offsetVertical;
    }

    private final BufferedImage frameBuffer;
    private final int[] pixels;
    private final double[] zBuffer = new double[RENDER_W];
    private final Map<Integer, int[]> texturas = new HashMap<>();

    public Renderizador3D() {
        this.frameBuffer = new BufferedImage(RENDER_W, RENDER_H, BufferedImage.TYPE_INT_RGB);
        this.pixels = ((DataBufferInt) frameBuffer.getRaster().getDataBuffer()).getData();
        generarTexturas();
    }

    public void renderizar(Graphics2D g2, int anchoPanel, int altoPanel,
                           MapaAula mapa, boolean puertaAbierta, boolean mostrarMinimapa) {
        renderPisoYTecho(mapa);
        renderParedes(mapa);
        renderSprites(mapa, puertaAbierta);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(frameBuffer, 0, 0, anchoPanel, altoPanel, null);

        if (mostrarMinimapa) {
            dibujarMinimapa(g2, mapa, puertaAbierta);
        }
    }

    // ==================== RAYCASTING PISO, TECHO Y PAREDES ====================

    private void renderPisoYTecho(MapaAula mapa) {
        int[] floorTex = texturas.get(TEX_FLOOR);
        int[] ceilTex = texturas.get(TEX_CEILING);

        double dirX = mapa.getDirX();
        double dirY = mapa.getDirY();
        double planeX = mapa.getPlaneX();
        double planeY = mapa.getPlaneY();
        double px = mapa.getPlayerX();
        double py = mapa.getPlayerY();

        double rayDirX0 = dirX - planeX;
        double rayDirY0 = dirY - planeY;
        double rayDirX1 = dirX + planeX;
        double rayDirY1 = dirY + planeY;
        double posZ = 0.5 * RENDER_H;

        for (int y = RENDER_H / 2 + 1; y < RENDER_H; y++) {
            int p = y - RENDER_H / 2;
            double rowDistance = posZ / p;
            double floorStepX = rowDistance * (rayDirX1 - rayDirX0) / RENDER_W;
            double floorStepY = rowDistance * (rayDirY1 - rayDirY0) / RENDER_W;
            double floorX = px + rowDistance * rayDirX0;
            double floorY = py + rowDistance * rayDirY0;

            int ceilY = RENDER_H - y - 1;
            int floorOff = y * RENDER_W;
            int ceilOff = ceilY * RENDER_W;

            for (int x = 0; x < RENDER_W; x++) {
                int tx = (int) (TEX_SIZE * (floorX - Math.floor(floorX))) & (TEX_SIZE - 1);
                int ty = (int) (TEX_SIZE * (floorY - Math.floor(floorY))) & (TEX_SIZE - 1);
                floorX += floorStepX;
                floorY += floorStepY;

                int idx = ty * TEX_SIZE + tx;
                pixels[floorOff + x] = aplicarNiebla(floorTex[idx], rowDistance);
                pixels[ceilOff + x] = aplicarNiebla(ceilTex[idx], rowDistance);
            }
        }
    }

    private void renderParedes(MapaAula mapa) {
        int[][] wallMap = mapa.getWallMap();
        double px = mapa.getPlayerX();
        double py = mapa.getPlayerY();
        double dirX = mapa.getDirX();
        double dirY = mapa.getDirY();
        double planeX = mapa.getPlaneX();
        double planeY = mapa.getPlaneY();

        for (int x = 0; x < RENDER_W; x++) {
            double cameraX = 2.0 * x / RENDER_W - 1.0;
            double rayDirX = dirX + planeX * cameraX;
            double rayDirY = dirY + planeY * cameraX;

            int mapX = (int) px;
            int mapY = (int) py;

            double deltaDistX = (rayDirX == 0) ? 1e30 : Math.abs(1.0 / rayDirX);
            double deltaDistY = (rayDirY == 0) ? 1e30 : Math.abs(1.0 / rayDirY);

            int stepX, stepY;
            double sideDistX, sideDistY;

            if (rayDirX < 0) {
                stepX = -1;
                sideDistX = (px - mapX) * deltaDistX;
            } else {
                stepX = 1;
                sideDistX = (mapX + 1.0 - px) * deltaDistX;
            }
            if (rayDirY < 0) {
                stepY = -1;
                sideDistY = (py - mapY) * deltaDistY;
            } else {
                stepY = 1;
                sideDistY = (mapY + 1.0 - py) * deltaDistY;
            }

            int hit = 0;
            int side = 0;
            while (hit == 0) {
                if (sideDistX < sideDistY) {
                    sideDistX += deltaDistX;
                    mapX += stepX;
                    side = 0;
                } else {
                    sideDistY += deltaDistY;
                    mapY += stepY;
                    side = 1;
                }
                if (mapX < 0 || mapX >= MapaAula.MAP_W || mapY < 0 || mapY >= MapaAula.MAP_H) {
                    hit = MapaAula.TEX_WALL;
                    break;
                }
                hit = wallMap[mapY][mapX];
            }

            double perpWallDist = (side == 0) ? (sideDistX - deltaDistX) : (sideDistY - deltaDistY);
            perpWallDist = Math.max(perpWallDist, 0.01);
            zBuffer[x] = perpWallDist;

            int lineHeight = (int) (RENDER_H / perpWallDist);
            int rawStart = -lineHeight / 2 + RENDER_H / 2;
            int drawStart = Math.max(0, rawStart);
            int drawEnd = Math.min(RENDER_H - 1, lineHeight / 2 + RENDER_H / 2);

            double wallX = (side == 0) ? (py + perpWallDist * rayDirY) : (px + perpWallDist * rayDirX);
            wallX -= Math.floor(wallX);

            int texX = (int) (wallX * TEX_SIZE);
            if ((side == 0 && rayDirX > 0) || (side == 1 && rayDirY < 0)) {
                texX = TEX_SIZE - texX - 1;
            }
            texX = Math.max(0, Math.min(TEX_SIZE - 1, texX));

            int[] tex = texturas.get(hit);
            double step = (double) TEX_SIZE / lineHeight;
            double texPos = (drawStart - rawStart) * step;

            for (int y = drawStart; y <= drawEnd; y++) {
                int texY = ((int) texPos) & (TEX_SIZE - 1);
                texPos += step;
                int color = tex[texY * TEX_SIZE + texX];
                if (side == 1) color = oscurecer(color, 0.84);
                pixels[y * RENDER_W + x] = aplicarNiebla(color, perpWallDist);
            }
        }
    }

    // ==================== SPRITES (MUEBLES + OBJETOS INTERACTIVOS) ====================

    private void renderSprites(MapaAula mapa, boolean puertaAbierta) {
        double px = mapa.getPlayerX();
        double py = mapa.getPlayerY();
        double dirX = mapa.getDirX();
        double dirY = mapa.getDirY();
        double planeX = mapa.getPlaneX();
        double planeY = mapa.getPlaneY();

        double pulso = Math.sin(System.currentTimeMillis() * 0.005) * 0.04;
        List<ItemRender> items = new ArrayList<>();

        // 1. Muebles del aula
        for (MapaAula.Mueble m : mapa.getMuebles()) {
            ItemRender it = new ItemRender();
            it.x = m.x;
            it.y = m.y;
            it.texturaId = m.texturaId;
            it.anchoEscala = m.anchoEscala;
            it.altoEscala = m.altoEscala;
            it.tipoAncla = m.altoPared ? 4 : 0;
            it.offsetVertical = 0.0;
            items.add(it);
        }

        // 2. Estaciones interactivas (libro, laptop, hoja, pizarra, salida)
        for (Estacion e : mapa.getEstaciones()) {
            ItemRender it = new ItemRender();
            it.x = e.x;
            it.y = e.y;

            if (e.esSalida) {
                it.texturaId = puertaAbierta ? SPR_SALIDA_ABIERTA : Estacion.SPR_SALIDA;
                it.anchoEscala = 0.65;
                it.altoEscala = 0.45;
                it.tipoAncla = 2;
                it.offsetVertical = puertaAbierta ? pulso : 0.0;
            } else if (e.resuelta) {
                it.texturaId = SPR_RESUELTO;
                it.anchoEscala = 0.36;
                it.altoEscala = 0.36;
                it.tipoAncla = e.ancla;
                it.offsetVertical = 0.0;
            } else {
                it.texturaId = e.tipoSprite;
                it.tipoAncla = e.ancla;
                if (e.tipoSprite == Estacion.SPR_HOJA) {
                    it.anchoEscala = 0.42;
                    it.altoEscala = 0.24;
                    it.offsetVertical = 0.0;
                } else if (e.tipoSprite == Estacion.SPR_LIBRO) {
                    it.anchoEscala = 0.48;
                    it.altoEscala = 0.34;
                    it.offsetVertical = pulso * 0.5;
                } else if (e.tipoSprite == Estacion.SPR_LAPTOP) {
                    it.anchoEscala = 0.56;
                    it.altoEscala = 0.40;
                    it.offsetVertical = 0.0;
                } else {
                    it.anchoEscala = 0.58;
                    it.altoEscala = 0.46;
                    it.offsetVertical = pulso;
                }
            }
            items.add(it);
        }

        for (ItemRender it : items) {
            double dx = px - it.x;
            double dy = py - it.y;
            it.distSq = dx * dx + dy * dy;
        }
        items.sort((a, b) -> Double.compare(b.distSq, a.distSq));

        double invDet = 1.0 / (planeX * dirY - dirX * planeY);

        for (ItemRender it : items) {
            double spriteX = it.x - px;
            double spriteY = it.y - py;

            double transformX = invDet * (dirY * spriteX - dirX * spriteY);
            double transformY = invDet * (-planeY * spriteX + planeX * spriteY);
            if (transformY <= 0.14) continue;

            int spriteScreenX = (int) ((RENDER_W / 2.0) * (1.0 + transformX / transformY));
            int lineHeight = (int) (RENDER_H / transformY);

            int spriteHeight = Math.abs((int) (lineHeight * it.altoEscala));
            int spriteWidth = Math.abs((int) (lineHeight * it.anchoEscala));
            if (spriteWidth <= 0 || spriteHeight <= 0) continue;

            int bobPx = (int) (lineHeight * it.offsetVertical);
            int rawStartY, rawEndY;

            if (it.tipoAncla == 0) { // Piso (muebles)
                rawEndY = RENDER_H / 2 + lineHeight / 2;
                rawStartY = rawEndY - spriteHeight;
            } else if (it.tipoAncla == 1) { // Encima de una mesa/pupitre
                rawEndY = RENDER_H / 2 + (int) (lineHeight * 0.18) + bobPx;
                rawStartY = rawEndY - spriteHeight;
            } else if (it.tipoAncla == 2) { // Altura media/pared (pizarra, salida)
                rawStartY = RENDER_H / 2 - spriteHeight / 2 + bobPx;
                rawEndY = rawStartY + spriteHeight;
            } else if (it.tipoAncla == 3) { // Pegado al suelo (hoja en el suelo)
                rawEndY = RENDER_H / 2 + lineHeight / 2;
                rawStartY = rawEndY - spriteHeight;
            } else { // Pared alta (AC, TV)
                rawStartY = RENDER_H / 2 - (int) (lineHeight * 0.45);
                rawEndY = rawStartY + spriteHeight;
            }

            int drawStartY = Math.max(0, rawStartY);
            int drawEndY = Math.min(RENDER_H - 1, rawEndY);

            int rawStartX = -spriteWidth / 2 + spriteScreenX;
            int rawEndX = spriteWidth / 2 + spriteScreenX;
            int drawStartX = Math.max(0, rawStartX);
            int drawEndX = Math.min(RENDER_W - 1, rawEndX);

            int[] tex = texturas.get(it.texturaId);
            if (tex == null) continue;

            for (int stripe = drawStartX; stripe <= drawEndX; stripe++) {
                if (transformY >= zBuffer[stripe]) continue;
                int texX = ((stripe - rawStartX) * TEX_SIZE) / spriteWidth;
                if (texX < 0 || texX >= TEX_SIZE) continue;

                for (int y = drawStartY; y <= drawEndY; y++) {
                    int texY = ((y - rawStartY) * TEX_SIZE) / spriteHeight;
                    if (texY < 0 || texY >= TEX_SIZE) continue;

                    int color = tex[texY * TEX_SIZE + texX];
                    if ((color & 0x00FFFFFF) != 0) {
                        pixels[y * RENDER_W + stripe] = aplicarNiebla(color, transformY);
                    }
                }
            }
        }
    }

    // ==================== MINIMAPA 2D ====================

    private void dibujarMinimapa(Graphics2D g2, MapaAula mapa, boolean puertaAbierta) {
        int scale = 9;
        int ox = 16;
        int oy = 84;
        int[][] wallMap = mapa.getWallMap();

        g2.setColor(new Color(8, 10, 20, 185));
        g2.fillRoundRect(ox - 5, oy - 5, MapaAula.MAP_W * scale + 10, MapaAula.MAP_H * scale + 10, 10, 10);

        for (int y = 0; y < MapaAula.MAP_H; y++) {
            for (int x = 0; x < MapaAula.MAP_W; x++) {
                int v = wallMap[y][x];
                if (v == 0) continue;
                if (v == MapaAula.TEX_WHITEBOARD) g2.setColor(Color.CYAN);
                else if (v == MapaAula.TEX_DOOR) g2.setColor(new Color(165, 98, 46));
                else if (v == MapaAula.TEX_COLUMN) g2.setColor(Color.WHITE);
                else g2.setColor(new Color(120, 125, 145));
                g2.fillRect(ox + x * scale, oy + y * scale, scale, scale);
            }
        }

        // Muebles
        g2.setColor(new Color(70, 105, 175, 180));
        for (MapaAula.Mueble m : mapa.getMuebles()) {
            if (!m.solido) continue;
            int sx = ox + (int) (m.x * scale);
            int sy = oy + (int) (m.y * scale);
            g2.fillRect(sx - 2, sy - 2, 4, 4);
        }

        // Estaciones interactivas (amarillo = pendiente, verde = resuelta/salida libre, rojo = salida bloqueada)
        for (Estacion e : mapa.getEstaciones()) {
            int ex = ox + (int) (e.x * scale);
            int ey = oy + (int) (e.y * scale);
            if (e.esSalida) {
                g2.setColor(puertaAbierta ? new Color(80, 255, 120) : new Color(235, 70, 70));
                g2.fillRect(ex - 4, ey - 3, 8, 6);
            } else if (e.resuelta) {
                g2.setColor(new Color(90, 210, 130));
                g2.fillOval(ex - 2, ey - 2, 5, 5);
            } else {
                g2.setColor(new Color(255, 215, 60));
                g2.fillOval(ex - 3, ey - 3, 7, 7);
            }
        }

        // Jugador
        int px = ox + (int) (mapa.getPlayerX() * scale);
        int py = oy + (int) (mapa.getPlayerY() * scale);
        g2.setColor(Color.RED);
        g2.fillOval(px - 3, py - 3, 6, 6);
        g2.setColor(Color.WHITE);
        g2.drawLine(px, py, px + (int) (mapa.getDirX() * 13), py + (int) (mapa.getDirY() * 13));
    }

    // ==================== GENERADOR DE TEXTURAS ====================

    private void generarTexturas() {
        texturas.put(MapaAula.TEX_WALL, crearPared());
        texturas.put(MapaAula.TEX_WHITEBOARD, crearPizarraPared());
        texturas.put(MapaAula.TEX_DOOR, crearPuerta());
        texturas.put(MapaAula.TEX_COLUMN, crearColumna());
        texturas.put(TEX_FLOOR, crearPiso());
        texturas.put(TEX_CEILING, crearTecho());

        texturas.put(MapaAula.SPR_DESK, crearPupitre());
        texturas.put(MapaAula.SPR_TEACHER_DESK, crearEscritorioDocente());
        texturas.put(MapaAula.SPR_PODIUM, crearPodio());
        texturas.put(MapaAula.SPR_MOBILE_BOARD, crearPizarraMovil());
        texturas.put(MapaAula.SPR_CLOTH_TABLE, crearMesaMantel());
        texturas.put(MapaAula.SPR_TRASH_CAN, crearBasurero());
        texturas.put(MapaAula.SPR_AC, crearAC());
        texturas.put(MapaAula.SPR_TV, crearTV());

        // Objetos interactivos del Escape Room
        texturas.put(Estacion.SPR_PIZARRA, crearMarcadorPizarra());
        texturas.put(Estacion.SPR_LIBRO, crearLibroOlvidado());
        texturas.put(Estacion.SPR_LAPTOP, crearLaptopPrendida());
        texturas.put(Estacion.SPR_HOJA, crearHojaEnSuelo());
        texturas.put(Estacion.SPR_SALIDA, crearCartelSalida(false));
        texturas.put(SPR_SALIDA_ABIERTA, crearCartelSalida(true));
        texturas.put(SPR_RESUELTO, crearCheckResuelto());
    }

    private int[] crearPared() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int g = ((x * 13 + y * 7) % 5) - 2;
                int c = rgb(228 + g, 226 + g, 216 + g);
                if (y >= 37 && y <= 41) c = rgb(78, 44, 27);
                else if (y >= 58) c = rgb(66, 36, 22);
                tex[y * TEX_SIZE + x] = c;
            }
        }
        return tex;
    }

    private int[] crearPizarraPared() {
        int[] tex = crearPared();
        for (int y = 12; y <= 44; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                if (y == 12 || y == 13 || y == 42 || y == 43) {
                    tex[y * TEX_SIZE + x] = rgb(162, 170, 178);
                } else if (y == 44) {
                    if (x > 20 && x < 44) tex[y * TEX_SIZE + x] = rgb(120, 128, 136);
                } else {
                    tex[y * TEX_SIZE + x] = rgb(246, 249, 252);
                }
            }
        }
        return tex;
    }

    private int[] crearPuerta() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean marco = x < 4 || x >= TEX_SIZE - 4 || y < 5;
                int grain = ((x * 29) % 11) - 5;
                int c = marco ? rgb(66, 35, 18) : rgb(110 + grain, 62 + grain / 2, 32);
                if (x == TEX_SIZE / 2) c = rgb(52, 26, 12);
                if (x >= 24 && x <= 27 && y >= 33 && y <= 39) c = rgb(205, 205, 210);
                tex[y * TEX_SIZE + x] = c;
            }
        }
        return tex;
    }

    private int[] crearColumna() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int c = (y >= 58) ? rgb(66, 36, 22) : rgb(238, 240, 242);
                if (x == 0 || x == TEX_SIZE - 1) c = rgb(195, 198, 202);
                tex[y * TEX_SIZE + x] = c;
            }
        }
        return tex;
    }

    private int[] crearPiso() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int tx = x % 32, ty = y % 32;
                int c = rgb(168, 135, 98);
                if (tx == 0 || ty == 0) c = rgb(120, 92, 64);
                else if ((tx == 5 || tx == 26 || ty == 5 || ty == 26)
                        && tx >= 5 && tx <= 26 && ty >= 5 && ty <= 26) {
                    c = rgb(146, 114, 80);
                }
                tex[y * TEX_SIZE + x] = c;
            }
        }
        return tex;
    }

    private int[] crearTecho() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int dx = x - 32, dy = y - 32;
                tex[y * TEX_SIZE + x] = (dx * dx + dy * dy < 22) ? rgb(255, 255, 248) : rgb(208, 208, 202);
            }
        }
        return tex;
    }

    private int[] crearPupitre() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 10, 12, 26, 36, rgb(30, 62, 145));
        fillRect(tex, 38, 12, 54, 36, rgb(30, 62, 145));
        fillRect(tex, 12, 15, 24, 33, rgb(42, 78, 172));
        fillRect(tex, 40, 15, 52, 33, rgb(42, 78, 172));
        fillRect(tex, 4, 24, 60, 32, rgb(218, 184, 138));
        fillRect(tex, 4, 31, 60, 34, rgb(176, 144, 102));
        fillRect(tex, 8, 34, 12, 63, rgb(30, 32, 38));
        fillRect(tex, 52, 34, 56, 63, rgb(30, 32, 38));
        fillRect(tex, 16, 36, 19, 63, rgb(24, 26, 30));
        fillRect(tex, 45, 36, 48, 63, rgb(24, 26, 30));
        return tex;
    }

    private int[] crearEscritorioDocente() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 4, 14, 60, 22, rgb(142, 84, 50));
        fillRect(tex, 6, 22, 58, 63, rgb(28, 30, 34));
        fillRect(tex, 8, 24, 56, 58, rgb(38, 40, 46));
        return tex;
    }

    private int[] crearPodio() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 14, 8, 50, 16, rgb(106, 60, 32));
        fillRect(tex, 18, 16, 46, 60, rgb(88, 48, 24));
        fillRect(tex, 12, 60, 52, 64, rgb(66, 35, 18));
        return tex;
    }

    private int[] crearPizarraMovil() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 6, 4, 58, 40, rgb(156, 162, 168));
        fillRect(tex, 9, 7, 55, 37, rgb(245, 248, 250));
        fillRect(tex, 10, 40, 14, 60, rgb(132, 138, 144));
        fillRect(tex, 50, 40, 54, 60, rgb(132, 138, 144));
        fillRect(tex, 8, 59, 16, 64, rgb(40, 42, 46));
        fillRect(tex, 48, 59, 56, 64, rgb(40, 42, 46));
        return tex;
    }

    private int[] crearMesaMantel() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 16; y < 64; y++) {
            for (int x = 6; x < 58; x++) {
                int fold = ((x / 5) % 2 == 0) ? 8 : 0;
                tex[y * TEX_SIZE + x] = rgb(44 + fold, 56 + fold, 72 + fold);
            }
        }
        return tex;
    }

    private int[] crearBasurero() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 20, 18, 44, 28, rgb(210, 214, 218));
        fillRect(tex, 18, 28, 46, 63, rgb(236, 238, 242));
        return tex;
    }

    private int[] crearAC() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 4, 16, 60, 48, rgb(238, 240, 244));
        fillRect(tex, 8, 38, 56, 44, rgb(65, 70, 76));
        return tex;
    }

    private int[] crearTV() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 4, 10, 60, 52, rgb(20, 22, 26));
        fillRect(tex, 7, 13, 57, 49, rgb(32, 38, 48));
        return tex;
    }

    // ---- Sprites de objetos interactivos ----

    /** Libro abierto sobre una mesa con marcador dorado. */
    private int[] crearLibroOlvidado() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        // Indicador dorado arriba
        fillRect(tex, 29, 4, 35, 16, rgb(255, 215, 65));
        fillRect(tex, 29, 19, 35, 24, rgb(255, 215, 65));
        // Tapa roja del libro
        fillRect(tex, 8, 36, 56, 60, rgb(165, 36, 42));
        // Paginas abiertas
        fillRect(tex, 11, 32, 31, 56, rgb(248, 244, 226));
        fillRect(tex, 33, 32, 53, 56, rgb(240, 236, 215));
        // Lomo central
        fillRect(tex, 31, 33, 33, 58, rgb(120, 95, 70));
        // Lineas de texto/ecuaciones en las paginas
        for (int y = 37; y <= 51; y += 4) {
            fillRect(tex, 14, y, 28, y + 2, rgb(55, 70, 120));
            fillRect(tex, 36, y, 50, y + 2, rgb(55, 70, 120));
        }
        return tex;
    }

    /** Laptop prendida con pantalla iluminada cian y codigo de algebra. */
    private int[] crearLaptopPrendida() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        // Marco de pantalla
        fillRect(tex, 10, 10, 54, 42, rgb(36, 40, 48));
        // Pantalla encendida brillante
        fillRect(tex, 13, 13, 51, 39, rgb(24, 175, 235));
        // Lineas de ecuacion en pantalla
        fillRect(tex, 17, 18, 45, 21, rgb(255, 255, 255));
        fillRect(tex, 17, 24, 38, 27, rgb(255, 235, 110));
        fillRect(tex, 17, 30, 42, 33, rgb(160, 255, 180));
        // Base y teclado
        fillRect(tex, 6, 42, 58, 50, rgb(70, 76, 88));
        fillRect(tex, 12, 44, 52, 48, rgb(30, 34, 42));
        return tex;
    }

    /** Hoja blanca tirada en el suelo con anotaciones matematicas. */
    private int[] crearHojaEnSuelo() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        // Destello dorado sobre la hoja
        fillRect(tex, 29, 10, 35, 22, rgb(255, 215, 65));
        fillRect(tex, 29, 25, 35, 30, rgb(255, 215, 65));
        // Hoja en perspectiva baja
        fillRect(tex, 12, 40, 52, 62, rgb(248, 250, 255));
        fillRect(tex, 12, 40, 52, 42, rgb(210, 215, 230));
        // Garabatos de algebra
        fillRect(tex, 17, 46, 45, 48, rgb(45, 85, 200));
        fillRect(tex, 17, 51, 40, 53, rgb(210, 50, 50));
        fillRect(tex, 17, 56, 47, 58, rgb(45, 85, 200));
        return tex;
    }

    /** Marcador brillante sobre la pizarra con simbolo de ecuacion. */
    private int[] crearMarcadorPizarra() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 10, 14, 54, 46, rgb(30, 42, 85));
        fillRect(tex, 13, 17, 51, 43, rgb(250, 252, 255));
        // Trazo azul y rojo simulando "x = ?"
        fillRect(tex, 17, 23, 27, 26, rgb(35, 90, 220));
        fillRect(tex, 20, 20, 24, 30, rgb(35, 90, 220));
        fillRect(tex, 31, 24, 38, 26, rgb(210, 45, 45));
        fillRect(tex, 31, 28, 38, 30, rgb(210, 45, 45));
        fillRect(tex, 42, 21, 47, 30, rgb(235, 160, 20));
        fillRect(tex, 43, 33, 46, 36, rgb(235, 160, 20));
        // Borde dorado
        fillRect(tex, 10, 14, 54, 16, rgb(255, 210, 60));
        fillRect(tex, 10, 44, 54, 46, rgb(255, 210, 60));
        return tex;
    }

    private int[] crearCartelSalida(boolean abierta) {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        int fondo = abierta ? rgb(35, 195, 95) : rgb(195, 48, 48);
        int borde = abierta ? rgb(190, 255, 205) : rgb(255, 195, 195);
        fillRect(tex, 8, 16, 56, 48, borde);
        fillRect(tex, 11, 19, 53, 45, fondo);
        // Candado / Flecha de salida
        if (abierta) {
            fillRect(tex, 20, 29, 40, 35, rgb(255, 255, 255));
            fillRect(tex, 34, 24, 44, 40, rgb(255, 255, 255));
        } else {
            fillRect(tex, 25, 22, 39, 31, rgb(255, 255, 255));
            fillRect(tex, 28, 25, 36, 31, fondo);
            fillRect(tex, 22, 30, 42, 42, rgb(255, 225, 90));
        }
        return tex;
    }

    private int[] crearCheckResuelto() {
        int[] tex = new int[TEX_SIZE * TEX_SIZE];
        fillRect(tex, 18, 18, 46, 46, rgb(55, 195, 110));
        fillRect(tex, 22, 22, 42, 42, rgb(85, 225, 140));
        fillRect(tex, 25, 33, 32, 39, rgb(255, 255, 255));
        fillRect(tex, 30, 27, 40, 37, rgb(255, 255, 255));
        return tex;
    }

    private void fillRect(int[] tex, int x0, int y0, int x1, int y1, int color) {
        for (int y = Math.max(0, y0); y < Math.min(TEX_SIZE, y1); y++) {
            for (int x = Math.max(0, x0); x < Math.min(TEX_SIZE, x1); x++) {
                tex[y * TEX_SIZE + x] = color;
            }
        }
    }

    private static int rgb(int r, int g, int b) {
        r = Math.max(0, Math.min(255, r));
        g = Math.max(0, Math.min(255, g));
        b = Math.max(0, Math.min(255, b));
        return (r << 16) | (g << 8) | b;
    }

    private static int oscurecer(int color, double factor) {
        int r = (int) (((color >> 16) & 0xFF) * factor);
        int g = (int) (((color >> 8) & 0xFF) * factor);
        int b = (int) ((color & 0xFF) * factor);
        return (r << 16) | (g << 8) | b;
    }

    private static int aplicarNiebla(int color, double dist) {
        double shade = Math.max(0.28, 1.0 - dist / 20.0);
        return oscurecer(color, shade);
    }
}