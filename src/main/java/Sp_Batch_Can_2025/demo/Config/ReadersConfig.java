package Sp_Batch_Can_2025.demo.Config;


import Sp_Batch_Can_2025.demo.Dto.SeatLocationRaw;
import Sp_Batch_Can_2025.demo.Dto.SpectatorEntryRaw;
import org.springframework.batch.item.file.MultiResourceItemReader;
import org.springframework.batch.item.json.JacksonJsonObjectReader;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.batch.item.xml.StaxEventItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

@Configuration
public class ReadersConfig {

    @Value("${app.input.jsonPattern:classpath:input/*.json}")
    private String jsonPattern;

    @Value("${app.input.xmlPattern:classpath:input/*.xml}")
    private String xmlPattern;

    @Bean
    public MultiResourceItemReader<SpectatorEntryRaw> jsonMultiReader() throws Exception {
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources(jsonPattern);

        JsonItemReader<SpectatorEntryRaw> delegate = new JsonItemReader<>();
        delegate.setName("jsonItemReader");
        delegate.setJsonObjectReader(new JacksonJsonObjectReader<>(SpectatorEntryRaw.class));

        MultiResourceItemReader<SpectatorEntryRaw> multi = new MultiResourceItemReader<>();
        multi.setName("jsonMultiReader");
        multi.setResources(resources);
        multi.setDelegate(delegate);
        return multi;
    }

    @Bean
    public MultiResourceItemReader<SpectatorEntryRaw> xmlMultiReader() throws Exception {
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources(xmlPattern);

        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        // ✅ super important : scanner le package DTO
        marshaller.setPackagesToScan("Sp_Batch_Can_2025.demo.Dto");
        marshaller.afterPropertiesSet();

        StaxEventItemReader<SpectatorEntryRaw> delegate = new StaxEventItemReader<>();
        delegate.setName("xmlItemReader");
        delegate.setUnmarshaller(marshaller);
        delegate.setFragmentRootElementName("spectatorEntry");
        // optionnel : évite certains warnings de state
        delegate.setSaveState(false);

        MultiResourceItemReader<SpectatorEntryRaw> multi = new MultiResourceItemReader<>();
        multi.setName("xmlMultiReader");
        multi.setResources(resources);
        multi.setDelegate(delegate);
        // optionnel : si aucun fichier XML, ne casse pas
        multi.setStrict(false);
        return multi;
    }

}
