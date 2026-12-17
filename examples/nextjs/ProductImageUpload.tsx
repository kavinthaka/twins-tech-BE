'use client'

import { useState } from 'react'

type Props = { productId: number, accessToken: string }

export default function ProductImageUpload({ productId, accessToken }: Props) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [url, setUrl] = useState('')

  async function upload(file: File) {
    setBusy(true)
    setError('')
    setUrl('')
    const base = `/api/products/${productId}/images`
    const authorization = `Bearer ${accessToken}`
    try {
      const ticket = await fetch(base + '/presign', {
        method: 'POST',
        headers: { authorization, 'Content-Type': 'application/json' },
        body: JSON.stringify({ contentType: file.type, bytes: file.size }),
      })
      if (!ticket.ok) throw new Error('Upload request failed (' + ticket.status + ')')
      const { id, uploadUrl } = (await ticket.json()).data
      const put = await fetch(uploadUrl, {
        method: 'PUT',
        headers: { 'Content-Type': file.type, 'If-None-Match': '*' },
        body: file,
      })
      if (!put.ok) throw new Error('S3 upload failed (' + put.status + ')')
      const result = await fetch(base + '/' + id + '/confirm', {
        method: 'POST', headers: { authorization },
      })
      if (!result.ok) throw new Error('Image verification failed (' + result.status + ')')
      setUrl((await result.json()).data.url)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Upload failed')
    } finally {
      setBusy(false)
    }
  }

  return <div>
    <label>Product image (up to 5 MiB)
      <input type="file" disabled={busy} accept="image/png,image/jpeg,image/webp"
        onChange={event => {
          const file = event.target.files?.[0]
          event.target.value = ''
          if (file) void upload(file)
        }} />
    </label>
    {busy && <p role="status">Uploading…</p>}
    {error && <p role="alert">{error}</p>}
    {url && <img src={url} alt="Uploaded product" width={240} />}
  </div>
}
