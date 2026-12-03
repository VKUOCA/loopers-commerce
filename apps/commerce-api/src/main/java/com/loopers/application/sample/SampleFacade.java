package com.loopers.application.sample;

import com.loopers.domain.sample.Sample;
import com.loopers.domain.sample.SampleRepository;
import com.loopers.support.config.ZaoneProperties;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class SampleFacade {

    private final SampleRepository sampleRepository;
    private final ZaoneProperties properties;

    public List<SampleInfo.Summary> list() {
        return sampleRepository.findAll().stream()
            .map(s -> new SampleInfo.Summary(s.sampleId(), s.name(), s.category(), url(s.thumbnail()), s.scenes().size()))
            .toList();
    }

    public SampleInfo.Detail get(String sampleId) {
        Sample s = sampleRepository.find(sampleId).orElseThrow(() -> new CoreException(ErrorType.SAMPLE_NOT_FOUND));
        Sample.Material m = s.material();
        List<SampleInfo.Scene> scenes = s.scenes().stream()
            .map(sc -> new SampleInfo.Scene(sc.sceneType(), sc.title(), sc.description(), true, sc.usageTransition(),
                sc.appliedFeatures(), sc.combinedMaterials(), sc.playExtensions(), sc.preUseChecks(),
                url(sc.image()), sc.imageCaption()))
            .toList();
        return new SampleInfo.Detail(s.sampleId(),
            new SampleInfo.Material(m.name(), m.materialTypes(), m.shapes(), m.features()), scenes);
    }

    private String url(String path) {
        if (path == null || path.startsWith("http")) {
            return path;
        }
        return properties.sample().imageBaseUrl().replaceAll("/$", "") + "/" + path;
    }
}
