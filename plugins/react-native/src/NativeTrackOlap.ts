import { TurboModuleRegistry, type TurboModule } from 'react-native';

export interface Spec extends TurboModule {
  mode(): Promise<string>;
  status(): Promise<string>;
  requestPermissions(): Promise<string>;
  recoveryStatus(): Promise<string>;
  batteryStatus(): Promise<string>;
  backgroundRestrictionStatus(): Promise<string>;
  showBatteryGuidance(): Promise<string>;
  init(): Promise<string>;
  startTracking(): Promise<string>;
  endTracking(): Promise<string>;
  punchState(): Promise<string>;
  sendAlert(code: number): Promise<string>;
  /** @deprecated Use init(). */
  start(): Promise<string>;
  refresh(): Promise<string>;
  logout(): Promise<string>;
  simulatePunch(): Promise<string>;
}

export default TurboModuleRegistry.getEnforcing<Spec>('TrackOlapLocation');
