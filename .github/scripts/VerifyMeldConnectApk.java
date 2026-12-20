import com.android.apksig.ApkVerifier;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HexFormat;

/** Check the APK using the official Android verifier, without parsing CLI output. */
class VerifyMeldConnectApk {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Expected APK and DER certificate paths");
        }
        X509Certificate expected;
        try (var input = Files.newInputStream(Path.of(args[1]))) {
            expected = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(input);
        }
        var result = new ApkVerifier.Builder(new File(args[0])).build().verify();
        if (!result.isVerified() || result.getSignerCertificates().size() != 1) {
            throw new IllegalStateException("APK must verify with exactly one signer: " + result.getErrors());
        }
        var actual = result.getSignerCertificates().get(0);
        var digest = MessageDigest.getInstance("SHA-256");
        System.out.println("Expected certificate SHA-256: " + HexFormat.of().formatHex(digest.digest(expected.getEncoded())));
        System.out.println("APK certificate SHA-256:      " + HexFormat.of().formatHex(digest.digest(actual.getEncoded())));
        if (!MessageDigest.isEqual(expected.getEncoded(), actual.getEncoded())) {
            throw new IllegalStateException("APK signing certificate differs from dedicated keystore");
        }
        System.out.println("Verified: APK uses the exact dedicated signing certificate.");
    }
}
