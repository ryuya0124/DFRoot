package df.root;

import static org.junit.Assert.assertArrayEquals;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Test;

public class BackendArchiveTest {
    @Test public void everyPackedDaemonMatchesItsOriginalBytes() throws Exception {
        String[][] cases = {
                {"kernelsu-next.ksud", "com.rifsxd.ksunext"},
                {"kernelsu-next-uapi5.ksud", "com.rifsxd.ksunext#uapi5"},
                {"kernelsu.ksud", "me.weishu.kernelsu"},
                {"kowsu.ksud", "com.kowx712.supermanager"},
                {"resukisu.ksud", "org.bakasu.bakasu"},
                {"sukisu.ksud", "com.sukisu.nova"},
        };
        Path archive = Path.of("src/main/assets/backends.tar.xz");
        for (String[] item : cases) {
            ByteArrayOutputStream decoded = new ByteArrayOutputStream();
            try (FileInputStream in = new FileInputStream(archive.toFile())) {
                BackendArchive.extract(in, item[0], decoded,
                        BackendCatalog.daemonSha256(item[1]));
            }
            assertArrayEquals(Files.readAllBytes(Path.of("../backends/pinned", item[0])),
                    decoded.toByteArray());
        }
    }
}
