import { PhoneInput } from 'react-international-phone'
import 'react-international-phone/style.css'

export default function PhoneField({ value, onChange, required = false }) {
  return (
    <PhoneInput
      defaultCountry="cm"
      value={value || ''}
      onChange={phone => onChange(phone)}
      required={required}
      inputProps={{
        autoComplete: 'tel',
        'aria-label': 'International WhatsApp number',
      }}
      inputClassName="pinmarket-phone-input"
      countrySelectorStyleProps={{
        buttonClassName: 'pinmarket-phone-country',
      }}
    />
  )
}
