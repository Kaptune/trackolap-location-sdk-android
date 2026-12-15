import { TurboModuleRegistry, type TurboModule } from 'react-native';

export interface Spec extends TurboModule {
  mode(): Promise<string>;
  status(): Promise<string>;
  requestPermissions(): Promise<string>;
  start(): Promise<string>;
  refresh(): Promise<string>;
  logout(): Promise<string>;
  simulatePunch(): Promise<string>;
}

export default TurboModuleRegistry.getEnforcing<Spec>('TrackOlapLocation');
