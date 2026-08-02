const STORAGE_KEY = 'cloudcostai_aws_connection';
const SECRET_PHRASE = 'CloudCostAI-AWS-Mock-Encryption-2026';

const textToUint8 = (text) => new TextEncoder().encode(text);
const uint8ToBase64 = (data) => btoa(String.fromCharCode(...new Uint8Array(data)));
const base64ToUint8 = (text) => Uint8Array.from(atob(text), (c) => c.charCodeAt(0));

const getCryptoKey = async () => {
  const hash = await crypto.subtle.digest('SHA-256', textToUint8(SECRET_PHRASE));
  return crypto.subtle.importKey('raw', hash, { name: 'AES-GCM' }, false, ['encrypt', 'decrypt']);
};

const encryptValue = async (value) => {
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const key = await getCryptoKey();
  const encrypted = await crypto.subtle.encrypt({ name: 'AES-GCM', iv }, key, textToUint8(value));
  return `${uint8ToBase64(iv)}:${uint8ToBase64(encrypted)}`;
};

const decryptValue = async (data) => {
  const [ivText, encryptedText] = data.split(':');
  const iv = base64ToUint8(ivText);
  const encrypted = base64ToUint8(encryptedText);
  const key = await getCryptoKey();
  const decrypted = await crypto.subtle.decrypt({ name: 'AES-GCM', iv }, key, encrypted);
  return new TextDecoder().decode(decrypted);
};

export const saveAwsConnection = async ({ awsAccountId, accountAlias, region, accessKeyId, secretAccessKey }) => {
  const payload = {
    awsAccountId,
    accountAlias,
    region,
    credentials: await encryptValue(JSON.stringify({ accessKeyId, secretAccessKey }))
  };

  localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
  return payload;
};

export const getAwsConnection = async () => {
  const stored = localStorage.getItem(STORAGE_KEY);
  if (!stored) return null;
  try {
    const parsed = JSON.parse(stored);
    return {
      awsAccountId: parsed.awsAccountId,
      accountAlias: parsed.accountAlias,
      region: parsed.region,
      credentials: await decryptValue(parsed.credentials)
    };
  } catch (error) {
    console.error('Failed to decrypt AWS connection', error);
    return null;
  }
};

export const disconnectAws = () => {
  localStorage.removeItem(STORAGE_KEY);
};

export const isAwsConnected = () => !!localStorage.getItem(STORAGE_KEY);
