package Sp_Batch_Can_2025.demo.Listener;


import Sp_Batch_Can_2025.demo.Dto.SpectatorEntryRaw;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SkipLoggingListener implements SkipListener<SpectatorEntryRaw, Object> {

    @Override
    public void onSkipInRead(Throwable t) {
        log.warn("SKIP in read: {}", t.getMessage());
    }

    @Override
    public void onSkipInProcess(SpectatorEntryRaw item, Throwable t) {
        log.warn("SKIP in process: reason={} item={}", t.getMessage(), item);
    }

    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        log.warn("SKIP in write: reason={} item={}", t.getMessage(), item);
    }
}
