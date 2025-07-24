package io.quarkiverse.quarkus.cloakedai.runtime.client;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.ironcorelabs.ironcore_alloy_java.AlloyException;
import com.ironcorelabs.ironcore_alloy_java.RotatableSecret;
import com.ironcorelabs.ironcore_alloy_java.Secret;
import com.ironcorelabs.ironcore_alloy_java.SecretPath;
import com.ironcorelabs.ironcore_alloy_java.Standalone;
import com.ironcorelabs.ironcore_alloy_java.StandaloneConfiguration;
import com.ironcorelabs.ironcore_alloy_java.StandaloneSecret;
import com.ironcorelabs.ironcore_alloy_java.StandardSecrets;
import com.ironcorelabs.ironcore_alloy_java.VectorSecret;

import io.quarkiverse.quarkus.cloakedai.runtime.config.IronCoreAlloyRuntimeConfig;

public class StandaloneBuilder {

    private final IronCoreAlloyRuntimeConfig config;

    public StandaloneBuilder(IronCoreAlloyRuntimeConfig ironCoreAlloyRuntimeConfig) {
        this.config = ironCoreAlloyRuntimeConfig;
    }

    public Standalone build() throws AlloyException {

        System.out.println(config.namedConfig().keySet());

        IronCoreAlloyRuntimeConfig.IronCoreAlloyConfig defaultConfig = config.defaultConfig();
        if (defaultConfig != null) {

            Optional<String> key = defaultConfig.vectorSecretKey();
            String data = "default";

            Map<SecretPath, VectorSecret> vectorSecrets = createVectorSecret(key, defaultConfig, data);
            StandardSecrets standardSecrets = createStandardSecret(defaultConfig);

            Map<SecretPath, RotatableSecret> deterministicSecrets = createDeterministicSecret(defaultConfig, data);

            StandaloneConfiguration config = new StandaloneConfiguration(standardSecrets, deterministicSecrets, vectorSecrets);
            return new Standalone(config);

        }

        return null;
    }

    private Map<SecretPath, RotatableSecret> createDeterministicSecret(
            IronCoreAlloyRuntimeConfig.IronCoreAlloyConfig defaultConfig, String data) throws AlloyException {
        StandaloneSecret standaloneDeterministicSecret = new StandaloneSecret(5,
                new Secret(getKey(defaultConfig.deterministicSecretKey(),
                        defaultConfig.generateRandomDeterministicKey().get())));

        StandaloneSecret inRotationDeterministicSecret = null;
        if (defaultConfig.deterministicInRotationSecretKey().isPresent()) {
            inRotationDeterministicSecret = new StandaloneSecret(6,
                    new Secret(defaultConfig.deterministicInRotationSecretKey().get().getBytes()));
        }

        return Map.of(new SecretPath(data), new RotatableSecret(standaloneDeterministicSecret, inRotationDeterministicSecret));
    }

    private StandardSecrets createStandardSecret(IronCoreAlloyRuntimeConfig.IronCoreAlloyConfig defaultConfig)
            throws AlloyException {
        byte[] standardKey = getKey(defaultConfig.standardSecretKey(), defaultConfig.generateRandomStandaloneKey().get());

        if (standardKey == null) {
            return new StandardSecrets(null, new ArrayList<>());
        }

        StandaloneSecret standardStandaloneSecret = new StandaloneSecret(3, new Secret(standardKey));
        return new StandardSecrets(4,
                List.of(standardStandaloneSecret));
    }

    private Map<SecretPath, VectorSecret> createVectorSecret(Optional<String> key,
            IronCoreAlloyRuntimeConfig.IronCoreAlloyConfig defaultConfig, String data) throws AlloyException {
        StandaloneSecret standaloneVectorSecret = new StandaloneSecret(1,
                new Secret(getKey(key,
                        defaultConfig.generateRandomVectorKey().get())));

        StandaloneSecret inRotationVectorSecret = null;
        if (defaultConfig.vectorInRotationSecretKey().isPresent()) {
            inRotationVectorSecret = new StandaloneSecret(2,
                    new Secret(defaultConfig.vectorInRotationSecretKey().get().getBytes()));
        }

        VectorSecret vectorSecret = new VectorSecret(defaultConfig.approximateFactor().get(),
                new RotatableSecret(standaloneVectorSecret, inRotationVectorSecret));

        return Collections.singletonMap(new SecretPath(data), vectorSecret);

    }

    private byte[] getKey(Optional<String> key, boolean autogenerate) {

        if (key.isPresent()) {
            return key.get().getBytes();
        } else {

            if (autogenerate) {
                SecureRandom secureRandom = new SecureRandom();
                byte[] keyBytes = new byte[32];
                secureRandom.nextBytes(keyBytes);

                return keyBytes;
            }

            // no key
            return null;
        }
    }
}
