import { registerPlugin } from '@capacitor/core';

type Result = Promise<{ value: string }>;
interface AndroidBridge {
  mode(): Result;
  status(): Result;
  requestPermissions(): Result;
  recoveryStatus(): Result;
  batteryStatus(): Result;
  backgroundRestrictionStatus(): Result;
  showBatteryGuidance(): Result;
  init(): Result;
  startTracking(): Result;
  endTracking(): Result;
  punchState(): Result;
  sendAlert(options: { code: number }): Result;
  /** @deprecated Use init(). */
  start(): Result;
  refresh(): Result;
  logout(): Result;
  simulatePunch(): Result;
}

const native = registerPlugin<AndroidBridge>('TrackOlapLocation');
const unwrap = ({ value }: { value: string }) => value;

export const TrackOlapLocation = {
  mode: () => native.mode().then(unwrap),
  status: () => native.status().then(unwrap),
  requestPermissions: () => native.requestPermissions().then(unwrap),
  recoveryStatus: () => native.recoveryStatus().then(unwrap),
  batteryStatus: () => native.batteryStatus().then(unwrap),
  backgroundRestrictionStatus: () => native.backgroundRestrictionStatus().then(unwrap),
  showBatteryGuidance: () => native.showBatteryGuidance().then(unwrap),
  init: () => native.init().then(unwrap),
  startTracking: () => native.startTracking().then(unwrap),
  endTracking: () => native.endTracking().then(unwrap),
  punchState: () => native.punchState().then(unwrap),
  sendAlert: (code: number) => native.sendAlert({ code }).then(unwrap),
  /** @deprecated Use init(). */
  start: () => native.start().then(unwrap),
  refresh: () => native.refresh().then(unwrap),
  logout: () => native.logout().then(unwrap),
  simulatePunch: () => native.simulatePunch().then(unwrap),
};
