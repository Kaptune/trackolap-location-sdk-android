import { registerPlugin } from '@capacitor/core';

type Result = Promise<{ value: string }>;
interface AndroidBridge {
  mode(): Result;
  status(): Result;
  requestPermissions(): Result;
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
  start: () => native.start().then(unwrap),
  refresh: () => native.refresh().then(unwrap),
  logout: () => native.logout().then(unwrap),
  simulatePunch: () => native.simulatePunch().then(unwrap),
};
