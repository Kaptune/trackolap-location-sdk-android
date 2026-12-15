import { Component, OnDestroy, OnInit, provideZonelessChangeDetection, signal } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { Capacitor } from '@capacitor/core';
import { TrackOlapLocation as sdk } from 'trackolap-location-capacitor';

@Component({
  selector: 'location-demo',
  templateUrl: './sample.html',
})
class LocationDemo implements OnInit, OnDestroy {
  mode = signal('');
  status = signal('IDLE');
  note = signal('');
  busy = signal(false);
  private timer?: ReturnType<typeof setInterval>;
  private destroyed = false;

  active() {
    return !['IDLE', 'STOPPED', 'REVOCATION_PENDING'].includes(this.status());
  }

  async ngOnInit() {
    if (Capacitor.getPlatform() !== 'android') {
      this.note.set('Open the Android sample to use the native plugin.');
      return;
    }
    try {
      const mode = await sdk.mode();
      this.status.set(await sdk.status());
      if (this.destroyed) return;
      this.mode.set(mode);
      this.timer = setInterval(() => {
        if (!this.busy() && !document.hidden) {
          sdk.status().then(value => this.status.set(value)).catch(() => this.note.set('Status unavailable'));
        }
      }, 1500);
    } catch { this.note.set('Android plugin unavailable'); }
  }

  async run(action: 'requestPermissions' | 'start' | 'simulatePunch' | 'refresh' | 'logout') {
    if (this.busy()) return;
    this.busy.set(true);
    this.note.set('');
    try {
      const result = await sdk[action]();
      if (action === 'requestPermissions') this.note.set(result);
      else this.status.set(result);
    } catch (error) {
      this.note.set(error instanceof Error ? error.message : 'Action unavailable');
    } finally { this.busy.set(false); }
  }

  ngOnDestroy() {
    this.destroyed = true;
    clearInterval(this.timer);
  }
}

bootstrapApplication(LocationDemo, { providers: [provideZonelessChangeDetection()] });
