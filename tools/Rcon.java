import java.io.*;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * 2026-12-08: tiny RCON client for the benchmark (tools/bench.ps1) to send commands to the headless test server.
 * Run: java tools/Rcon.java <port> <password> <command> [command...]
 */
public class Rcon {
    public static void main(String[] a) throws Exception {
        try (Socket s = new Socket("127.0.0.1", Integer.parseInt(a[0]))) {
            DataInputStream in = new DataInputStream(s.getInputStream());
            OutputStream out = s.getOutputStream();
            send(out, 1, 3, a[1]);                       // 3 = login
            if (read(in) == -1) throw new IOException("RCON login failed");
            for (int i = 2; i < a.length; i++) {
                send(out, i, 2, a[i]);                   // 2 = command
                read(in);
            }
        }
    }

    static void send(OutputStream out, int id, int type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(14 + b.length).order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(10 + b.length).putInt(id).putInt(type).put(b).put((byte) 0).put((byte) 0);
        out.write(buf.array());
        out.flush();
    }

    static int read(DataInputStream in) throws IOException {
        byte[] lenB = in.readNBytes(4);
        int len = ByteBuffer.wrap(lenB).order(ByteOrder.LITTLE_ENDIAN).getInt();
        byte[] p = in.readNBytes(len);
        ByteBuffer buf = ByteBuffer.wrap(p).order(ByteOrder.LITTLE_ENDIAN);
        int id = buf.getInt();
        buf.getInt();
        String body = new String(p, 8, Math.max(0, len - 10), StandardCharsets.UTF_8);
        if (!body.isBlank()) System.out.println(body.replaceAll("§.", ""));
        return id;
    }
}
