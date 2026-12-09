import type {ItemRequest, ShoppingItem} from '../types/index.ts'

export interface ItemFormValues {
    name: string
    categoryId: string
    quantity: string
    unit: string
    note: string
}

export function toItemFormValues(item: ShoppingItem | null): ItemFormValues {
    return {
        name: item?.name ?? '', categoryId: item ? String(item.categoryId) : '',
        quantity: item?.quantity?.toString().replace('.', ',') ?? '', unit: item?.unit ?? '', note: item?.note ?? '',
    }
}

export function toItemRequest(values: ItemFormValues): ItemRequest {
    if (!values.name.trim()) throw new Error('Enter an item name.')
    const categoryId = Number(values.categoryId)
    if (!Number.isSafeInteger(categoryId) || categoryId <= 0) throw new Error('Select a category.')
    const rawQuantity = values.quantity.trim()
    if (rawQuantity && (!/^(?:\d+(?:[.,]\d*)?|[.,]\d+)$/.test(rawQuantity) || !/[1-9]/.test(rawQuantity))) {
        throw new Error('Quantity must be a positive whole or decimal number.')
    }
    if (values.note.length > 250) throw new Error('Notes must not exceed 250 characters.')
    // Send the decimal as text so the backend can round it at full input precision.
    return {
        name: values.name.trim(), categoryId, quantity: rawQuantity.replace(',', '.') || null,
        unit: values.unit.trim() || null, note: values.note.trim() || null,
    }
}
