package dev.phyce.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** The forest's ground, its grass, ferns and caps, and a firefly: shapes made here and formed by mesh.vsh. */
public final class Forest {
	private Forest() {}
	private static Shape land, floor, fly;

	/** Collects corners the way {@link Shape} wants them. */
	private static final class Sheet {
		final List<float[]> at = new ArrayList<>(); final List<int[]> look = new ArrayList<>(); final List<float[]> uv = new ArrayList<>(); final List<Integer> order = new ArrayList<>();
		int corner(double x, double y, double z, int rgba, int material, float u, float v) { at.add(new float[] {(float) x, (float) y, (float) z}); look.add(new int[] {rgba, material}); uv.add(new float[] {u, v}); return at.size() - 1; }
		void quad(int a, int b, int c, int d) { for (int i : new int[] {a, b, c, a, c, d}) order.add(i); }
		dev.phyce.core.Mesh.Part part(String name) {
			int n = at.size(); float[] p = new float[n * 3], t = new float[n * 2]; byte[] normal = new byte[n * 3], color = new byte[n * 4], mat = new byte[n * 4];
			for (int i = 0; i < n; i++) { System.arraycopy(at.get(i), 0, p, i * 3, 3); System.arraycopy(uv.get(i), 0, t, i * 2, 2); normal[i * 3 + 1] = 127; for (int k = 0; k < 4; k++) { color[i * 4 + k] = (byte) (look.get(i)[0] >> 24 - k * 8); mat[i * 4 + k] = (byte) (look.get(i)[1] >> 24 - k * 8); } }
			return new dev.phyce.core.Mesh.Part(name, 0, 0, 0, p, normal, color, mat, t, order.stream().mapToInt(i -> i).toArray());
		}
	}

	private static Shape land() {
		if (land != null) return land;
		Sheet s = new Sheet(); int n = 160; for (int i = 0; i <= n; i++) for (int j = 0; j <= n; j++) s.corner(i * 2 - 160, 0, j * 2 - 160, 0xffffffff, 0xf20000ff, 0, 0);
		for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { int a = i * (n + 1) + j; s.quad(a, a + 1, a + n + 2, a + n + 1); }
		return land = new Shape("land", List.of(s.part("land")));
	}

	/** Blades, ferns and caps. In the material: how wide their field is, what it is, and how much it glows. The field moves along with the player in whole steps, so it has no edge. */
	private static Shape floor() {
		if (floor != null) return floor;
		Random r = new Random(7); Sheet s = new Sheet();
		for (int n = 0; n < 7000; n++) {
			float u = r.nextFloat(), v = r.nextFloat(); int z = r.nextInt(256); double turn = r.nextDouble() * 6.283, size = 0.7 + 0.75 * z / 255;
			for (int k = 0; k < 7; k++) {
				double a = k * 2.4 + turn, d = (0.04 + k % 4 * 0.06) * size, h = (0.26 + k % 5 * 0.07) * size, x = Math.cos(a) * d, y = Math.sin(a) * d, w = 0.019 * size, px = -Math.sin(a) * w, pz = Math.cos(a) * w, tx = x + Math.cos(a) * 0.11 * size, tz = y + Math.sin(a) * 0.11 * size; int low = (k % 3 != 0 ? 0x55703200 : 0x75884000) | z, high = (k % 3 != 0 ? 0x8fae5600 : 0xb5ca6e00) | z, m = 46 << 24 | 0xff;
				s.quad(s.corner(x - px, 0, y - pz, low, m, u, v), s.corner(x + px, 0, y + pz, low, m, u, v), s.corner(tx + px * 0.15, h, tz + pz * 0.15, high, m, u, v), s.corner(tx - px * 0.15, h, tz - pz * 0.15, high, m, u, v));
			}
		}
		for (int n = 0; n < 700; n++) {
			float u = r.nextFloat(), v = r.nextFloat(); int z = r.nextInt(256); double turn = r.nextDouble() * 6.283, size = 0.7 + 0.7 * z / 255; int m = 62 << 24 | 0xff;
			for (int k = 0; k < 7; k++) for (int j = 0; j < 8; j++) for (int q : new int[] {-1, 1}) {
				double a = k * 0.9 + turn, f = j / 8.0, d = 0.1 + f * 0.75, h = Math.sin(f * 2.3) * 0.5, w = (0.17 * (1 - f) + 0.03) * q, c = Math.cos(a), e = Math.sin(a); int col = (q > 0 ? 0x5f8f4a00 : 0x4c7a3c00) | z;
				s.quad(s.corner(c * d * size, h * size, e * d * size, col, m, u, v), s.corner(c * (d + .05) * size, (h + .02) * size, e * (d + .05) * size, col, m, u, v), s.corner((c * (d + .1) - e * w) * size, (h - .03) * size, (e * (d + .1) + c * w) * size, col, m, u, v), s.corner((c * (d + .04) - e * w * .9) * size, (h - .04) * size, (e * (d + .04) + c * w * .9) * size, col, m, u, v));
			}
		}
		for (int n = 0; n < 420; n++) {
			float u = r.nextFloat(), v = r.nextFloat(); int z = r.nextInt(256); double size = 0.7 + 0.8 * z / 255, spin = r.nextDouble() * 6.283;
			for (double[] c : new double[][] {{0, 0, .2, .09}, {.13, .05, .13, .06}, {-.06, .12, .1, .05}}) { double cx = c[0] * Math.cos(spin) - c[1] * Math.sin(spin), cz = c[0] * Math.sin(spin) + c[1] * Math.cos(spin); dome(s, cx * size, 0, cz * size, 0.014 * size, c[2] * size, 0xefe3d000 | z, 58 << 24, u, v, 5, 1); dome(s, cx * size, c[2] * size, cz * size, c[3] * size, 0.62 * c[3] * size, 0xffffff00 | z, 58 << 24 | 0xff << 16 | 150 << 8, u, v, 9, 3); }
		}
		return floor = new Shape("floor", List.of(s.part("floor")));
	}

	/** Half a ball, or with one ring a stalk. */
	private static void dome(Sheet s, double x, double y, double z, double r, double h, int color, int material, float u, float v, int seg, int rings) {
		int[][] row = new int[rings + 1][seg];
		for (int i = 0; i <= rings; i++) for (int k = 0; k < seg; k++) { double a = k * Math.PI * 2 / seg, b = rings == 1 ? 1 : Math.cos(i * Math.PI / 2 / rings), up = rings == 1 ? i : Math.sin(i * Math.PI / 2 / rings); row[i][k] = s.corner(x + Math.cos(a) * r * b, y + h * up, z + Math.sin(a) * r * b, color, material, u, v); }
		for (int i = 0; i < rings; i++) for (int k = 0; k < seg; k++) s.quad(row[i][k], row[i + 1][k], row[i + 1][(k + 1) % seg], row[i][(k + 1) % seg]);
	}

	public static Shape fly() {
		if (fly != null) return fly;
		Sheet s = new Sheet(); dome(s, 0, 0, 0, 0.024, 0.024, 0xffffffff, 0x8000ffff, 0, 0, 6, 2); dome(s, 0, 0, 0, 0.024, -0.024, 0xffffffff, 0x8000ffff, 0, 0, 6, 2);
		return fly = new Shape("fly", List.of(s.part("fly")));
	}

	public static void land(SubmitNodeCollector to, PoseStack at, int ground, int glow, int light) { Meshes.draw(to, land(), at, ground, light, glow); }
	public static void floor(SubmitNodeCollector to, PoseStack at, int ground, int glow, int light) { Meshes.draw(to, floor(), at, ground, light, glow); }
}
